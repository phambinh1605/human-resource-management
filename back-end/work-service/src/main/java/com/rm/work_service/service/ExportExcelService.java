package com.rm.work_service.service;

import com.rm.work_service.utils.XLXUtils;
import com.rm.work_service.utils.jxls_command.StringUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExportExcelService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExportExcelService.class);

    public ByteArrayOutputStream downloadXlsUtils(String templateName, Map<String, Object> map) throws IOException {
        return downloadXlsUtils(templateName, map, new HashMap<>());
    }


    public ByteArrayOutputStream downloadXlsUtils(String templateName, Map<String, Object> map, Map<String, Object> funcMap) throws IOException {
        InputStream in = null;
        funcMap.put("StringUtils", new StringUtils());
        ByteArrayOutputStream out = null;
        try {
//            if (!ObjectUtils.isEmpty(map)) {
            out = new ByteArrayOutputStream();
//                in = new FileInputStream(ResourceUtils.getFile(templatePath + templateName));
//                in = ExportExcelService.class.getResourceAsStream("/" + templatePath  + templateName);
            Resource resource = new ClassPathResource("jxls_template/" + templateName);
            in = resource.getInputStream();
            XLXUtils.exportExcel(in, out, map, funcMap);
//            }
        } catch (IOException e) {
            throw e;
        } finally {
            try {
                if (out != null) {
                    out.flush();
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (IOException e) {
                LOGGER.error("Error download : ", e);
            }
        }
        return out;
    }

}