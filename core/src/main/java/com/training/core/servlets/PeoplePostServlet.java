
package com.training.core.servlets;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;

import org.apache.sling.commons.json.JSONObject;
import org.apache.sling.commons.json.JSONException;

import org.osgi.service.component.annotations.Component;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/people",
                "sling.servlet.methods=POST"
        }
)
public class PeoplePostServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;

    private static final String DATA_PATH =
            "/content/sunnycloud/data";

    @Override
    protected void doPost(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ResourceResolver resolver =
                request.getResourceResolver();

        try {

            // 1. Read the incoming JSON
            StringBuilder body = new StringBuilder();
            String line;

            try (BufferedReader reader = request.getReader()) {
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            }

            JSONObject input =
                    new JSONObject(body.toString());

            // 2. Read and validate the fields
            String name = input.optString("name", "").trim();
            String qualification =
                    input.optString("qualification", "").trim();
            String designation =
                    input.optString("designation", "").trim();
            String email = input.optString("email", "").trim();

            int experience = input.optInt("experience", -1);

            if (name.isEmpty()
                    || qualification.isEmpty()
                    || designation.isEmpty()
                    || email.isEmpty()
                    || experience < 0) {

                response.sendError(
                        SlingHttpServletResponse.SC_BAD_REQUEST,
                        "Please provide all required fields"
                );
                return;
            }

            // 3. Get the existing content/data node
            Resource dataResource =
                    resolver.getResource(DATA_PATH);

            if (dataResource == null) {
                response.sendError(
                        SlingHttpServletResponse.SC_NOT_FOUND,
                        "Content data node not found"
                );
                return;
            }

            // 4. Find or create the people child node
            Resource peopleResource =
                    dataResource.getChild("people");

            if (peopleResource == null) {

                Map<String, Object> parentProperties =
                        new HashMap<>();

                parentProperties.put(
                        "jcr:primaryType",
                        "nt:unstructured"
                );

                peopleResource = resolver.create(
                        dataResource,
                        "people",
                        parentProperties
                );
            }

            // 5. Create a unique person node
            String personId =
                    "person-" + UUID.randomUUID();

            Map<String, Object> properties =
                    new HashMap<>();

            properties.put(
                    "jcr:primaryType",
                    "nt:unstructured"
            );

            properties.put("name", name);
            properties.put("qualification", qualification);
            properties.put("designation", designation);
            properties.put("experience", experience);
            properties.put("email", email);

            resolver.create(
                    peopleResource,
                    personId,
                    properties
            );

            // 6. Persist everything in JCR
            resolver.commit();

            // 7. Return success response
            JSONObject result = new JSONObject();

            result.put("status", "success");
            result.put("message", "Person saved successfully");
            result.put("id", personId);

            response.setStatus(
                    SlingHttpServletResponse.SC_CREATED
            );

            response.getWriter().write(result.toString());

        } catch (JSONException e) {

            response.sendError(
                    SlingHttpServletResponse.SC_BAD_REQUEST,
                    "Invalid JSON request"
            );

        } catch (PersistenceException e) {

            resolver.revert();

            response.sendError(
                    SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to store data in JCR"
            );
        }
    }
}
