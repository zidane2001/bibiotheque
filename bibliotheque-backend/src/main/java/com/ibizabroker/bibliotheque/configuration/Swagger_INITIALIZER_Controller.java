package com.ibizabroker.bibliotheque.configuration;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class Swagger_INITIALIZER_Controller {

    @GetMapping(value = "/swagger-ui/swagger-initializer.js", produces = "application/javascript")
    @ResponseBody
    public String swaggerInitializer() {
        return "window.onload = function() {\n"
                + "  window.ui = SwaggerUIBundle({\n"
                + "    url: '/v3/api-docs',\n"
                + "    dom_id: '#swagger-ui',\n"
                + "    deepLinking: true,\n"
                + "    presets: [\n"
                + "      SwaggerUIBundle.presets.apis,\n"
                + "      SwaggerUIStandalonePreset\n"
                + "    ],\n"
                + "    plugins: [\n"
                + "      SwaggerUIBundle.plugins.DownloadUrl\n"
                + "    ],\n"
                + "    layout: 'StandaloneLayout'\n"
                + "  });\n"
                + "};\n";
    }
}
