package com.mwu.one.module.system.dal.dataobject;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * JPA 基础实体对象
 *
 * @author mwu
 */
@Data
// @MappedSuperclass 是 JPA 提供的注解，用于标记一个类为“映射超类”。被标记的类不会映射到数据库表，
// 但其字段会被继承的实体类映射到对应的表中。例如，BaseDO 中定义的 createTime、creator 等字段会被子类继承并映射到数据库表中，而 BaseDO 本身不会生成表。
@MappedSuperclass
@JsonInclude(JsonInclude.Include.NON_NULL)
// 以在 Jackson 反序列化客户端请求时阻止覆盖审计字段（creator/createTime/updater/updateTime），同时保留 allowGetters = true 允许这些字段在响应中被序列化返回。
@JsonIgnoreProperties(value = {"creator", "createTime", "updater", "updateTime"}, allowGetters = true)
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseDO implements Serializable {

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    /**
     * 最后更新时间
     */
    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者，目前使用 SysUser 的 id 编号
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */
    @CreatedBy
    @Column(name = "creator", updatable = false, length = 64)
    private String creator;

    /**
     * 更新者，目前使用 SysUser 的 id 编号
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */
    @LastModifiedBy
    @Column(name = "updater", length = 64)
    private String updater;

    /**
     * 是否删除
     */
    @Column(name = "deleted")
    private Boolean deleted = false;

    /**
     * 把 creator、createTime、updateTime、updater 都清空，避免前端直接传递 creator 之类的字段，直接就被更新了
     * 。clean() 会把当前服务器端对象的这些字段设为 null，可以防止“前端传来的值”被保存或使用（用于把用户提交的 creator/createTime... 清除）。但它只有在你调用它后才生效，且不会阻止服务器在保存后通过审计填入这些字段，也不会阻止序列化时把这些字段返回给前端（除非你同时配置 Jackson 不序列化它们 或 使用 DTO）。
     */
    public void clean(){
        this.creator = null;
        this.createTime = null;
        this.updater = null;
        this.updateTime = null;
    }
}
