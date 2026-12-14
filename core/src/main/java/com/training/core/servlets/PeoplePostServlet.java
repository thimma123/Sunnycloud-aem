package com.training.core.servlets;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.commons.json.JSONObject;
import org.osgi.service.component.annotations.Component;

@Component(service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/people",
                "sling.servlet.methods=POST",
                "sling.servlet.methods=GET"
        }
)
public class PeoplePostServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final String DATA_PATH = "/content/sunnycloud/data";
    private static final String PEOPLE_PATH = DATA_PATH + "/people";

    @Override
    protected void doPost(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        ResourceResolver resolver = request.getResourceResolver();
        try {
            String name = request.getParameter("name");
            String qualification = request.getParameter("qualification");
            String designation = request.getParameter("designation");
            String experience = request.getParameter("experience");
            String email = request.getParameter("email");
            if (name == null || name.trim().isEmpty()) {
                response.sendError(400, "Name is required");
                return;
            }
            name = name.trim();
            String personId = name.toLowerCase()
                    .replaceAll("[^a-z0-9]+", "-")
                    .replaceAll("^-|-$", "");

            Resource peopleResource = resolver.getResource(PEOPLE_PATH);
            if (peopleResource == null) {
                Resource dataResource = resolver.getResource(DATA_PATH);
                if (dataResource == null) {
                    response.sendError(404, "Data node not found");
                    return;
                }
                Map<String, Object> parentProperties = new HashMap<>();
                parentProperties.put("jcr:primaryType", "nt:unstructured");
                peopleResource = resolver.create(dataResource, "people", parentProperties
                );
            }
            if (peopleResource.getChild(personId) != null) {
                response.sendError(409, "Person already exists");
                return;
            }
            Map<String, Object> properties = new HashMap<>();
            properties.put("jcr:primaryType", "nt:unstructured");
            properties.put("name", name);
            properties.put("qualification", qualification);
            properties.put("designation", designation);
            properties.put("experience", experience);
            properties.put("email", email);

            // Create person node
            resolver.create(peopleResource, personId, properties);

            resolver.commit();

            JSONObject result = new JSONObject();

            result.put("status", "success");
            result.put("message", "Person saved successfully");
            result.put("id", personId);

            response.setStatus(201);
            response.getWriter().write(result.toString());

        } catch (PersistenceException e) {

            resolver.revert();

            response.sendError(500, "Unable to save person details");
        } catch (Exception e) {

            response.sendError(500, "Something went wrong");
        }
    }

    // GET - Retrieve person details
    @Override
    protected void doGet(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ResourceResolver resolver = request.getResourceResolver();

        String personId = request.getParameter("id");

        if (personId == null || personId.trim().isEmpty()
                || personId.contains("/")) {

            response.sendError(400, "Person ID is required");
            return;
        }

        Resource personResource =
                resolver.getResource(PEOPLE_PATH + "/" + personId);

        if (personResource == null) {
            response.sendError(404, "Person not found");
            return;
        }

        ValueMap properties = personResource.getValueMap();

        try {

            JSONObject result = new JSONObject();

            result.put("id", personId);
            result.put("name", properties.get("name", ""));
            result.put("qualification", properties.get("qualification", ""));
            result.put("designation", properties.get("designation", ""));
            result.put("experience", properties.get("experience", ""));
            result.put("email", properties.get("email", ""));

            response.getWriter().write(result.toString());

        } catch (Exception e) {
            response.sendError(500, "Unable to retrieve person details");
        }
    }
}
