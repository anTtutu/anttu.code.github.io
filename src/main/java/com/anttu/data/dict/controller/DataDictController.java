package com.anttu.data.dict.controller;

import com.anttu.data.dict.service.DataDictService;
import com.anttu.data.dict.vo.DataBaseInfoVo;
import com.anttu.data.dict.vo.DataDictExportFileVo;
import com.anttu.data.dict.vo.ExportDataVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 *
 * @ClassName：DataDictController
 * @Description：数据字典 controller
 * @author：Anttu
 * @Date：25/11/2022 17:10
 */
@Tag(name = "数据字典", description = "根据前端动态输入的数据库信息创建 HikariCP 连接，查询元数据并导出数据字典")
@RestController
@RequestMapping("/data/dict")
public class DataDictController {

    @Resource
    private DataDictService dataDictService;

    @Operation(summary = "查询数据字典（预览）", description = "根据数据库连接信息动态连接目标库，返回表与字段结构数据")
    @PostMapping("/query")
    public ExportDataVo queryDataDict(@Valid @RequestBody DataBaseInfoVo dataBaseInfoVo) {
        return dataDictService.query(dataBaseInfoVo);
    }

    @Operation(summary = "导出数据字典", description = "根据数据库连接信息动态连接目标库并导出为指定格式（excel/word/markdown/html）")
    @PostMapping("/export")
    public ResponseEntity<byte[]> exportDataDict(@Valid @RequestBody DataBaseInfoVo dataBaseInfoVo) {
        DataDictExportFileVo file = dataDictService.export(dataBaseInfoVo);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(file.getContentType()));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(file.getFileName(), StandardCharsets.UTF_8)
                .build());
        return ResponseEntity.ok().headers(headers).body(file.getContent());
    }

    @Operation(summary = "测试数据库连接", description = "测试数据库连接是否可用，返回连接成功状态和数据库元数据信息")
    @PostMapping("/test-connection")
    public ResponseEntity<Map<String, Object>> testConnection(@Valid @RequestBody DataBaseInfoVo dataBaseInfoVo) {
        boolean connected = dataDictService.testConnection(dataBaseInfoVo);
        Map<String, Object> result = new HashMap<>();
        result.put("success", connected);
        result.put("message", connected ? "连接成功" : "连接失败");
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "数据字典页面", description = "返回数据字典前端页面")
    @GetMapping(value = "/page", produces = MediaType.TEXT_HTML_VALUE)
    public String dataDictPage() {
        return dataDictService.getHtmlPage();
    }
}
