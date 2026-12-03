package com.travelplanner.controller;

import com.travelplanner.service.CollectService;
import com.travelplanner.util.Codes;
import com.travelplanner.util.Config;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

/**
 * 서버(웹 애플리케이션)가 시작될 때 모든 지역의 데이터를 자동 수집한다. (collect.onstart=true 일 때만. 기본은 꺼짐)
 * 수집은 별도 스레드에서 실행하므로 서버 시작이 지연되지 않는다.
 * config.properties 로 조절: collect.onstart(true/false, 기본 false), collect.types(콘텐츠유형 코드, 쉼표 구분), collect.rows(한 번에 받는 건수), collect.max(지역·유형당 최대 건수)
 */
@WebListener
public class StartupCollectListener implements ServletContextListener {
    private static final Logger LOG = Logger.getLogger(StartupCollectListener.class.getName());
    private ExecutorService executor;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        if (!Boolean.parseBoolean(Config.get("collect.onstart", "false"))) {
            LOG.info("[수집] collect.onstart=false 이므로 시작 시 자동 수집을 건너뜁니다.");
            return;
        }
        List<Integer> types = new ArrayList<>();
        for (String t : Config.get("collect.types", "12,14,28,32,38,39").split(",")) {
            try {
                int code = Integer.parseInt(t.trim());
                if (Codes.TYPES.containsKey(code)) types.add(code);
            } catch (NumberFormatException ignored) { }
        }
        if (types.isEmpty()) types.add(12);
        int rows = 100;
        try { rows = Math.min(Math.max(Integer.parseInt(Config.get("collect.rows", "100")), 1), 200); }
        catch (NumberFormatException ignored) { }

        int max = 1000;
        try { max = Math.max(Integer.parseInt(Config.get("collect.max", "1000")), rows); }
        catch (NumberFormatException ignored) { }

        final int fRows = rows;
        final int fMax = max;
        executor = Executors.newSingleThreadExecutor(r -> {
            Thread th = new Thread(r, "startup-collect");
            th.setDaemon(true);
            return th;
        });
        LOG.info("[수집] 서버 시작 자동 수집 시작: 전 지역(" + Codes.AREAS.size() + "곳) × 유형 " + types + ", 한 번에 " + fRows + "건씩, 지역·유형당 최대 " + fMax + "건");
        executor.submit(() -> new CollectService().collectAll(types, fRows, fMax));
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (executor != null) executor.shutdownNow();
    }
}
