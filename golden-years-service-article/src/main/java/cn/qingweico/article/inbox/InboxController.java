package cn.qingweico.article.inbox;

import cn.qingweico.core.base.BaseController;
import cn.qingweico.entity.User;
import cn.qingweico.exception.CustomException;
import cn.qingweico.global.RedisConst;
import cn.qingweico.result.Response;
import cn.qingweico.result.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/inbox")
public class InboxController extends BaseController {
    private final InboxService inbox;
    private final InboxSocketAccess access;

    InboxController(InboxService inbox, InboxSocketAccess access) {
        this.inbox = inbox;
        this.access = access;
    }

    @ModelAttribute
    public void disableCaching(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }

    @GetMapping("/counts")
    public Result counts() {
        return Result.ok(inbox.counts(viewer()));
    }

    @GetMapping("/notices")
    public Result notices(@RequestParam String category, @RequestParam(required = false) String before) {
        return Result.ok(inbox.notices(viewer(), category, before));
    }

    @PostMapping("/notices/read")
    public Result readNotices(@RequestParam String category, @RequestParam String id,
                              @RequestParam(defaultValue = "false") boolean through) {
        inbox.readNotices(viewer(), category, id, through);
        return Result.ok();
    }

    @GetMapping("/threads")
    public Result threads(@RequestParam(required = false) String before) {
        return Result.ok(inbox.threads(viewer(), before));
    }

    @GetMapping("/threads/{peer}")
    public Result history(@PathVariable String peer, @RequestParam(required = false) String before) {
        return Result.ok(inbox.history(viewer(), peer, before));
    }

    @PostMapping("/threads/{peer}/read")
    public Result readMessages(@PathVariable String peer, @RequestParam String through) {
        inbox.readMessages(viewer(), peer, through);
        return Result.ok();
    }

    @GetMapping("/people")
    public Result search(@RequestParam(defaultValue = "") String keyword) {
        return Result.ok(inbox.search(viewer(), keyword));
    }

    @GetMapping("/people/{peer}")
    public Result person(@PathVariable String peer) {
        return Result.ok(inbox.person(viewer(), peer));
    }

    @PostMapping("/socket-ticket")
    public Result ticket(@RequestHeader("Authorization") String token,
                         @RequestHeader(value = "Origin", defaultValue = "") String origin) {
        return Result.ok(Collections.singletonMap("ticket", access.issue(viewer(), token, origin)));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result invalid(IllegalArgumentException error) {
        return Result.error(error.getMessage());
    }

    private String viewer() {
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null || user.getId() == null) {
            throw new CustomException(Response.TICKET_INVALID);
        }
        return user.getId();
    }
}
