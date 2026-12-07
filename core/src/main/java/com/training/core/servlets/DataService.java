package com.training.core.servlets;

import com.training.core.services.ReadDummyJson;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import java.io.IOException;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/practice",
//                "sling.servlet.resource=/apps/sunnycloud/components/callaservletviaajax",
                "sling.servlet.methods=GET",
                "sling.servlet.extensions=txt"
        }
)
public class DataService extends SlingSafeMethodsServlet {

    @Reference
    ReadDummyJson readDummyJson;

    @Override
    protected void doGet(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        ResourceResolver resolver =
                request.getResourceResolver();

        try {

            String jsonfromService =
                    readDummyJson.getDatafromDummyJsonApi();

            Resource resource =
                    resolver.getResource("/content/sunnycloud/data");

            if (resource == null) {
                response.setStatus(404);
                response.getWriter().write(
                        "Target resource not found"
                );
                return;
            }

            ModifiableValueMap map =
                    resource.adaptTo(ModifiableValueMap.class);

            if (map == null) {
                response.setStatus(500);
                response.getWriter().write(
                        "Unable to adapt resource to ModifiableValueMap"
                );
                return;
            }

            map.put("json", jsonfromService);

            resolver.commit();

            response.getWriter().write(
                    "Json Creation is Successful"
            );

        } catch (Exception e) {

            response.setStatus(500);

            response.getWriter().write(
                    "Json Creation is Unsuccessful: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
