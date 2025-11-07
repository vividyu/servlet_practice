package com.example.resource.dao;

import com.example.resource.model.Resource;

import java.util.Date;
import java.util.List;

/**
 * 资源数据访问接口
 */
public interface ResourceDao {
    
    /**
     * 根据ID查询资源
     * @param id 资源ID
     * @return Resource 资源对象
     */
    Resource findById(Integer id);
    
    /**
     * 根据资源编号查询资源
     * @param resourceCode 资源编号
     * @return Resource 资源对象
     */
    Resource findByResourceCode(String resourceCode);
    
    /**
     * 分页查询资源列表
     * @param offset 偏移量
     * @param limit 每页数量
     * @return List<Resource> 资源列表
     */
    List<Resource> findByPage(int offset, int limit);
    
    /**
     * 根据条件查询资源列表（支持分页）
     * @param resourceName 资源名称（模糊查询）
     * @param category 类别
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param offset 偏移量
     * @param limit 每页数量
     * @return List<Resource> 资源列表
     */
    List<Resource> findByConditions(String resourceName, String category, 
                                    Date startTime, Date endTime, int offset, int limit);
    
    /**
     * 统计资源总数
     * @return 总数
     */
    int count();
    
    /**
     * 根据条件统计资源数量
     * @param resourceName 资源名称（模糊查询）
     * @param category 类别
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总数
     */
    int countByConditions(String resourceName, String category, Date startTime, Date endTime);
    
    /**
     * 插入新资源
     * @param resource 资源对象
     * @return 影响的行数
     */
    int insert(Resource resource);
    
    /**
     * 更新资源
     * @param resource 资源对象
     * @return 影响的行数
     */
    int update(Resource resource);
    
    /**
     * 删除资源
     * @param id 资源ID
     * @return 影响的行数
     */
    int delete(Integer id);
    
    /**
     * 批量插入资源
     * @param resources 资源列表
     * @return 成功插入的数量
     */
    int batchInsert(List<Resource> resources);
}
