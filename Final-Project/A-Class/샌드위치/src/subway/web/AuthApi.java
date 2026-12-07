package subway.web;

import subway.AppContext;
import subway.domain.user.User;
import subway.service.MemberService;

/** 로그인·회원가입·비회원·로그아웃과 메뉴판 조회 (로그인 없이 쓸 수 있는 기능) */
public class AuthApi {

    private final AppContext context;
    private final MemberService memberService;

    public AuthApi(AppContext context) {
        this.context = context;
        this.memberService = context.getMemberService();
    }

    public void register(WebServer server) {
        server.route("GET", "/api/menu", r -> JsonViews.menu(context.getCatalog()));

        server.route("GET", "/api/session", r ->
                r.session() == null ? Json.obj("loggedIn", false) : JsonViews.session(r.session()));

        server.route("POST", "/api/login", r -> {
            User user = memberService.login(r.form().get("id"))
                    .orElseThrow(() -> new ApiException(400, "존재하지 않는 아이디입니다."));
            return JsonViews.session(server.startSession(r.exchange(), user));
        });

        server.route("POST", "/api/signup", r -> {
            User user = memberService.signUp(r.form().get("id"), r.form().get("name"));
            context.save();
            return JsonViews.session(server.startSession(r.exchange(), user));
        });

        server.route("POST", "/api/guest", r ->
                JsonViews.session(server.startSession(r.exchange(), memberService.createGuest())));

        server.route("POST", "/api/logout", r -> {
            server.endSession(r.exchange());
            return null;
        });
    }
}
