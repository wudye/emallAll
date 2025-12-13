package com.mwu.one.module.system.dal.dataobject.dept;



import com.mwu.one.module.system.dal.dataobject.BaseDO;
import jakarta.persistence.*;
import lombok.*;

/**
 * 岗位表
 *
 * @author ruoyi
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "system_post")
public class PostDO extends BaseDO {

    /**
     * 岗位序号
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 岗位名称
     */
    private String name;
    /**
     * 岗位编码
     */
    private String code;
    /**
     * 岗位排序
     */
    private Integer sort;
    /**
     * 状态
     *
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
