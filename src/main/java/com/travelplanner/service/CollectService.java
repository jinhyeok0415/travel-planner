package com.travelplanner.service;

import com.travelplanner.dao.PlaceDAO;
import com.travelplanner.model.Place;

import java.io.IOException;
import com.travelplanner.util.Codes;

import java.sql.SQLException;
import java.util.Collection;
import java.util.logging.Logger;
import java.util.List;

/** API 에서 받아 DB 에 저장하는 수집 작업. */
public class CollectService {
    private final TourApiClient api = new TourApiClient();
    private final PlaceDAO dao = new PlaceDAO();

    /** @return [수집 건수, 신규 저장, 갱신] */
    public int[] collect(int areaCode, int contentTypeId, int rows) throws IOException, SQLException {
        return collectPage(areaCode, contentTypeId, 1, rows);
    }

    /** 지정한 페이지 하나를 받아 저장한다. */
    private int[] collectPage(int areaCode, int contentTypeId, int pageNo, int rows) throws IOException, SQLException {
        List<Place> places = api.fetchAreaBased(areaCode, contentTypeId, pageNo, rows);
        int[] r = dao.upsertAll(places);
        return new int[]{places.size(), r[0], r[1]};
    }

    /** 일시적인 네트워크 오류(연결 시간 초과 등)에 대비해 한 번 더 시도한다. */
    private int[] collectPageWithRetry(int area, int type, int page, int rows) throws IOException, SQLException {
        try {
            return collectPage(area, type, page, rows);
        } catch (IOException e) {
            try { Thread.sleep(1500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); throw e; }
            return collectPage(area, type, page, rows);
        }
    }

    /** 한 지역·유형의 데이터를 페이지를 넘기며 maxTotal 건까지(또는 더 없을 때까지) 모두 받는다. */
    private int[] collectAllPages(int area, int type, int pageSize, int maxTotal) throws IOException, SQLException {
        int got = 0, added = 0, updated = 0;
        for (int page = 1; got < maxTotal; page++) {
            int[] r = collectPageWithRetry(area, type, page, pageSize);
            got += r[0]; added += r[1]; updated += r[2];
            if (r[0] < pageSize) break; // 마지막 페이지
        }
        return new int[]{got, added, updated};
    }

    /**
     * 모든 지역 × 지정한 유형을 순서대로 수집한다. 한 건이 실패해도 나머지는 계속 진행한다.
     * API 키 오류처럼 계속 실패하는 경우를 대비해 연속 5회 실패하면 중단한다.
     * @return [성공 호출 수, 실패 호출 수, 신규 합계, 갱신 합계]
     */
    public int[] collectAll(Collection<Integer> types, int rows, int maxPerType) {
        Logger log = Logger.getLogger(CollectService.class.getName());
        int ok = 0, fail = 0, added = 0, updated = 0, streak = 0;
        outer:
        for (int area : Codes.AREAS.keySet()) {
            for (int type : types) {
                if (Thread.currentThread().isInterrupted()) break outer;
                try {
                    int[] r = collectAllPages(area, type, rows, maxPerType);
                    ok++; streak = 0; added += r[1]; updated += r[2];
                    log.info("[수집] " + Codes.area(area) + "/" + Codes.type(type) + " " + r[0] + "건 (신규 " + r[1] + ", 갱신 " + r[2] + ")");
                } catch (IOException | SQLException e) {
                    String msg = String.valueOf(e.getMessage());
                    if (msg.contains("HTTP 429") || msg.contains("요청제한")) { // 일일 호출 한도 초과: 재시도해도 소용없으므로 즉시 중단
                        log.severe("[수집 중단] TourAPI 일일 요청 한도를 초과했습니다. 한도가 초기화된 뒤(보통 다음 날) 다시 시작하세요. 재시작할 때마다 전체 수집이 실행되므로 개발 중 잦은 재시작은 한도를 소진합니다.");
                        fail++;
                        break outer;
                    }
                    fail++; streak++;
                    log.warning("[수집 실패] " + Codes.area(area) + "/" + Codes.type(type) + " : " + e.getMessage());
                    if (streak >= 5) { log.severe("[수집 중단] 연속 5회 실패 — API 키/네트워크/DB 설정을 확인하세요."); break outer; }
                }
            }
        }
        log.info("[수집 완료] 성공 " + ok + "회, 실패 " + fail + "회, 신규 " + added + "건, 갱신 " + updated + "건");
        return new int[]{ok, fail, added, updated};
    }

    /** 소개글이 비어 있으면 API 로 한 번 받아 저장한다(지연 로딩). 실패해도 화면은 계속 보여준다. */
    public void ensureOverview(Place p) {
        if (p.getOverview() != null && !p.getOverview().isBlank()) return;
        try {
            String ov = api.fetchOverview(p.getContentId());
            if (ov != null && !ov.isBlank()) {
                dao.updateOverview(p.getContentId(), ov);
                p.setOverview(ov);
            }
        } catch (IOException | SQLException ignored) {
            // 소개글은 부가 정보이므로 실패를 무시한다.
        }
    }
}
