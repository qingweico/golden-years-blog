package cn.qingweico.core.service;

import cn.qingweico.util.PagedResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author zqw
 * @date 2021/9/10
 */
public class BaseService {
    public static <T> PagedResult queryPage(BaseMapper<T> mapper, LambdaQueryWrapper<T> query,
                                        int page, int pageSize) {
        int size = Math.max(1, Math.min(pageSize, 100));
        int currentPage = Math.max(1, page);
        LambdaQueryWrapper<T> countQuery = query.clone();
        countQuery.getExpression().getOrderBy().clear();
        if (countQuery.getSqlSelect() != null) {
            countQuery.select(countQuery.getEntityClass(), field -> false);
        }
        long total = mapper.selectCount(countQuery);
        query.last("LIMIT " + (currentPage - 1L) * size + ", " + size);
        PagedResult result = new PagedResult();
        result.setRows(mapper.selectList(query));
        result.setCurrentPage(currentPage);
        result.setTotalNumber(total);
        result.setTotalPage((total + size - 1) / size);
        return result;
    }

    public PagedResult setterPagedGrid(List<?> list,
                                       Integer page) {
        // 分页 TODO
        return new PagedResult();
    }
}
