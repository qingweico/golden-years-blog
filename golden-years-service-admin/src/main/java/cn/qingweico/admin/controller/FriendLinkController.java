package cn.qingweico.admin.controller;

import cn.qingweico.admin.mapper.FriendLinkMapper;
import cn.qingweico.result.Result;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class FriendLinkController {
    private final FriendLinkMapper friendLinkMapper;

    public FriendLinkController(FriendLinkMapper friendLinkMapper) {
        this.friendLinkMapper = friendLinkMapper;
    }

    @GetMapping("/fl/portal/list")
    public Result getPortalLinks() {
        return Result.ok(friendLinkMapper.selectPortalLinks());
    }

    @PreAuthorize("@ss.hasPermi('blog:friendLink:list')")
    @GetMapping("/fl/admin")
    public Result list() {
        return Result.ok(friendLinkMapper.selectActiveLinks());
    }

    @PreAuthorize("@ss.hasPermi('blog:friendLink:list')")
    @PostMapping("/fl/admin")
    public Result create(@RequestBody LinkInput input) {
        if (!input.isValid()) {
            return Result.error("请输入有效的名称和 HTTP 或 HTTPS 网址");
        }
        friendLinkMapper.insert(IdWorker.getIdStr(), input.linkName.trim(), input.linkUrl.trim());
        return Result.ok();
    }

    @PreAuthorize("@ss.hasPermi('blog:friendLink:list')")
    @PutMapping("/fl/admin/{id}")
    public Result update(@PathVariable String id, @RequestBody LinkInput input) {
        if (!input.isValid()) {
            return Result.error("请输入有效的名称和 HTTP 或 HTTPS 网址");
        }
        return friendLinkMapper.update(id, input.linkName.trim(), input.linkUrl.trim()) == 1
                ? Result.ok() : Result.error("友情链接不存在");
    }

    @PreAuthorize("@ss.hasPermi('blog:friendLink:list')")
    @DeleteMapping("/fl/admin/{id}")
    public Result remove(@PathVariable String id) {
        return friendLinkMapper.softDelete(id) == 1 ? Result.ok() : Result.error("友情链接不存在");
    }

    @Data
    public static class LinkInput {
        private String linkName;
        private String linkUrl;

        private boolean isValid() {
            if (linkName == null || linkName.trim().isEmpty() || linkName.trim().length() > 128
                    || linkUrl == null || linkUrl.trim().length() > 2048) {
                return false;
            }
            try {
                URI uri = URI.create(linkUrl.trim());
                return ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))
                        && uri.getHost() != null && uri.getUserInfo() == null;
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
    }
}
