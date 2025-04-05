package com.zrx.mapper;

import com.mybatisflex.core.BaseMapper;
import com.zrx.model.entity.OjProblemSubmit;
import com.zrx.model.vo.TopSubmitterVo;

import java.util.List;

public interface OjProblemSubmitMapper extends BaseMapper<OjProblemSubmit> {
    List<TopSubmitterVo> findTop3Submitters();
}
