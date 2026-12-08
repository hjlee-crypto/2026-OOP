package Boundary;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

/** 영상/채널 화면만 담당한다. 영상 데이터 Entity와 별개. */
public final class Video extends Menu {
    private final UiController controller;
    public Video(Scanner input, UiController controller) {
        super(input);
        this.controller = Objects.requireNonNull(controller);
    }
    @Override
    public void showMenu() {
        while (true) {
            System.out.println("\n===== VIDEO =====");
            System.out.println("1. 영상 및 채널 검색\n0. 돌아가기");
            switch (choice()) {
                case "1": search(); break;
                case "0": return;
                default: invalid();
            }
        }
    }
    private void search() {
        String keyword = read("검색어 또는 채널 ID (0: 취소): ").trim();
        if (keyword.equals("0")) return;
        if (keyword.isEmpty()) { System.out.println("검색어를 입력해주세요."); return; }
        Optional<List<SearchResult>> response = controller.search(keyword);
        if (response.isEmpty()) { showStatus("영상 및 채널 검색", UiController.Status.UNAVAILABLE); return; }
        List<SearchResult> results = response.get();
        if (results.isEmpty()) { System.out.println("검색 결과가 없습니다."); return; }
        while (true) {
            System.out.println("\n===== 검색 결과 =====");
            for (int i = 0; i < results.size(); i++) {
                SearchResult result = results.get(i);
                String label = result.getKind() == SearchResult.Kind.VIDEO ? "[영상] " : "[채널] ";
                System.out.println((i + 1) + ". " + label + result.getTitle());
            }
            System.out.println("0. 돌아가기");
            String selected = choice();
            if (selected.equals("0")) return;
            int index;
            try { index = Integer.parseInt(selected) - 1; }
            catch (NumberFormatException e) { invalid(); continue; }
            if (index < 0 || index >= results.size()) { invalid(); continue; }
            SearchResult result = results.get(index);
            if (result.getKind() == SearchResult.Kind.VIDEO) showVideo(result);
            else showChannel(result.getChannelId());
        }
    }
    private void showVideo(SearchResult result) {
        while (true) {
            System.out.println("\n===== 영상 상세 =====");
            System.out.println("제목: " + result.getTitle());
            System.out.println("채널: " + result.getChannel());
            System.out.println("1. 채널 이동\n2. 영상 재생\n0. 돌아가기");
            switch (choice()) {
                case "1": showChannel(result.getChannelId()); break;
                case "2": showStatus("영상 재생", controller.play(result.getId())); break;
                case "0": return;
                default: invalid();
            }
        }
    }
    private void showChannel(String channel) {
        while (true) {
            System.out.println("\n===== 채널 상세 =====");
            String name = controller.channelName(channel);
            if (name == null) { System.out.println("채널을 찾을 수 없습니다."); return; }
            System.out.println("채널명: " + name + " (" + channel + ")");
            System.out.println("구독자: " + controller.subscriberCount(channel));
            if (controller.isLoggedIn())
                System.out.println(controller.isSubscribed(channel) ? "구독 중" : "미구독");
            System.out.println("1. 채널 구독\n0. 돌아가기");
            switch (choice()) {
                case "1": showStatus("채널 구독", controller.subscribe(channel)); break;
                case "0": return;
                default: invalid();
            }
        }
    }
}
