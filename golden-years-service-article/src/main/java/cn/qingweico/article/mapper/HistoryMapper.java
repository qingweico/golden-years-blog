package cn.qingweico.article.mapper;

import cn.qingweico.entity.History;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;

/**
 * @author zqw
 * @date 2022/5/6
 */
@Repository
public interface HistoryMapper extends BaseMapper<History> {
    void upsertVisit(History visit);
}
