package org.hnit.cardemo.controller;

import jakarta.servlet.http.HttpSession;
import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.User;
import org.hnit.cardemo.mapper.UserMapper;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.hnit.cardemo.common.Access.PASSWORDS;
import static org.hnit.cardemo.common.ApiException.*;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final Access access;
    private final UserMapper users;
    private final RentalData data;
    private final SecureRandom random = new SecureRandom();

    public UserController(Access access, UserMapper users, RentalData data) {
        this.access = access;
        this.users = users;
        this.data = data;
    }

    record Session(User user, boolean demo) {}
    record Challenge(String code, long expires) {}

    @GetMapping("/session")
    public Result<Session> session() {
        return Result.success(new Session(access.current(), data.demo()));
    }

    @PostMapping("/code")
    public Result<String> code(@RequestBody Map<String,String> body, HttpSession session) {
        require(data.demo() && RentalData.DEMO_PHONE.equals(body.get("phone")), "验证码仅限本地演示账号");
        String code = String.valueOf(random.nextInt(900000) + 100000);
        session.setAttribute("code", new Challenge(code, System.currentTimeMillis() + 300000));
        return Result.success(code);
    }

    @PostMapping("/login")
    public Result<User> login(@RequestBody Map<String,String> body, HttpSession session) {
        User user;
        if (body.containsKey("code")) {
            Challenge challenge;
            synchronized (session) {
                challenge = (Challenge) session.getAttribute("code");
                session.removeAttribute("code");
            }
            require(data.demo() && RentalData.DEMO_PHONE.equals(body.get("phone")) &&
                challenge != null && challenge.expires > System.currentTimeMillis() &&
                challenge.code.equals(body.get("code")), "验证码无效，请重新获取");
            user = users.selectByAccount(RentalData.DEMO_PHONE);
        } else {
            String account = body.getOrDefault("account", body.getOrDefault("username", body.get("phone")));
            user = users.selectByAccount(account);
            String password = body.get("password");
            require(user != null && validPassword(password) && PASSWORDS.matches(password, user.password), "账号或密码错误");
        }
        require(user != null && user.status == 1, "账号不可用");
        access.login(user);
        return Result.success(user);
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody Map<String,String> body) {
        User user = new User();
        user.username = body.getOrDefault("account",body.get("username"));
        user.phone = body.get("phone");
        String password = body.get("password");
        require(user.username != null && user.username.matches("[a-zA-Z0-9_一-龥]{2,24}")
                && !user.username.matches("[0-9]+") && !"admin".equalsIgnoreCase(user.username), "用户名须为 2–24 位，不能是纯数字或保留名");
        require(user.phone != null && user.phone.matches("1[3-9][0-9]{9}"), "手机号格式不正确");
        require(validPassword(password), "密码须为 8–64 位，最多 72 字节");
        user.password = PASSWORDS.encode(password);
        user.status = 1;
        users.insert(user);
        access.login(user);
        return Result.success(user);
    }

    private boolean validPassword(String password) {
        return validText(password,64) && password.length() >= 8 && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    @GetMapping("/info")
    public Result<User> info(@RequestParam(required=false) Long id) {
        if (id != null) access.owner(id);
        return Result.success(access.user());
    }

    @PutMapping("/password")
    public Result<Void> password(@RequestBody Map<String,String> body) {
        User user = access.user();
        String old = body.get("currentPassword"), next = body.get("newPassword");
        require(validPassword(old) && PASSWORDS.matches(old, user.password), "当前密码不正确");
        require(validPassword(next) && !next.equals(old), "请设置不同的 8–64 位密码，最多 72 字节");
        require(users.updatePassword(user.id, PASSWORDS.encode(next), user.authVersion) == 1, "请重新登录");
        access.logout();
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        access.logout();
        return Result.success();
    }
}
