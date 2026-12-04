
package com.training.core.servlets;

import com.training.core.utils.CommonUtils;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import java.io.IOException;
import java.util.Iterator;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/updatePageTitles",
                "sling.servlet.methods=POST"
        }
)
public class UpdatePageTitlesServlet extends SlingAllMethodsServlet {

    private static final Logger LOG =
            LoggerFactory.getLogger(UpdatePageTitlesServlet.class);

    private static final String PARENT_PATH =
            "/content/sunnycloud/us/en/servlet-practice";

    private static final String SUFFIX = " - Updated";

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    protected void doPost(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        ResourceResolver resolver = null;

        try {

            // Get WRITE service resolver using CommonUtils
            resolver = CommonUtils.getWriteResolver(resolverFactory);

            // Get parent resource
            Resource parentResource = resolver.getResource(PARENT_PATH);

            if (parentResource == null) {
                response.sendError(404, "Parent resource not found");
                return;
            }

            // Get PageManager
            PageManager pageManager =
                    resolver.adaptTo(PageManager.class);

            if (pageManager == null) {
                response.sendError(500, "PageManager unavailable");
                return;
            }

            // Get parent page
            Page parentPage = pageManager.getPage(PARENT_PATH);

            if (parentPage == null) {
                response.sendError(400, "Parent is not an AEM page");
                return;
            }

            // Get immediate child pages
            Iterator<Page> children = parentPage.listChildren();

            int updatedCount = 0;
            int skippedCount = 0;

            while (children.hasNext()) {

                Page childPage = children.next();

                LOG.info("Processing page: {}", childPage.getPath());

                // Get jcr:content
                Resource contentResource =
                        childPage.getContentResource();

                if (contentResource == null) {
                    skippedCount++;
                    continue;
                }

                // Adapt to ModifiableValueMap
                ModifiableValueMap properties =
                        contentResource.adaptTo(ModifiableValueMap.class);

                if (properties == null) {
                    skippedCount++;
                    continue;
                }

                // Read existing title
                String title =
                        properties.get("jcr:title", String.class);

                if (title == null || title.trim().isEmpty()) {
                    skippedCount++;
                    continue;
                }

                // Prevent duplicate suffix
                if (title.endsWith(SUFFIX)) {
                    skippedCount++;
                    continue;
                }

                // Update title
                properties.put("jcr:title", title + SUFFIX);

                updatedCount++;

                LOG.info("Updated title: {}", title + SUFFIX);
            }

            // Save changes
            resolver.commit();

            response.getWriter().write(
                    "Title update completed successfully!\n" +
                            "Updated Pages: " + updatedCount + "\n" +
                            "Skipped Pages: " + skippedCount
            );

        } catch (Exception e) {

            LOG.error("Error updating page titles", e);

            if (resolver != null && resolver.isLive()) {
                resolver.revert();
            }

            response.sendError(
                    500,
                    "Unable to update page titles. Check error logs."
            );

        } finally {

            if (resolver != null && resolver.isLive()) {
                resolver.close();
            }
        }
    }
}
