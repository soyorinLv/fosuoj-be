package com.zrx;

import com.zrx.model.vo.TopSubmitterVo;
import com.zrx.service.OjProblemSubmitService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * @version 1.0
 * @author: lkl
 */
@SpringBootTest
public class GetTop10Test {
    @Resource
    private OjProblemSubmitService ojProblemSubmitService;
    @Test
    void test_01(){
        List<TopSubmitterVo> hotUserTop10 = ojProblemSubmitService.getHotUserTop10();
        System.out.println(hotUserTop10);

    }
}
