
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
                "sling.servlet.methods=POST",
                "sling.servlet.extensions=txt"
        }
)
public class UpdatePageTitlesServlet extends SlingAllMethodsServlet {

    private static final Logger LOG =
            LoggerFactory.getLogger(UpdatePageTitlesServlet.class);

    private static final String PARENT_PATH =
            "/content/sunnycloud/us/en";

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

            // 1. Get WRITE service resolver using CommonUtils
            resolver = CommonUtils.getWriteResolver(resolverFactory);

            if (resolver == null || !resolver.isLive()) {
                response.sendError(500, "Unable to obtain service ResourceResolver");
                return;
            }

            LOG.info("Service ResourceResolver obtained successfully");

            // 2. Check whether parent resource exists
            Resource parentResource = resolver.getResource(PARENT_PATH);

            if (parentResource == null) {
                response.sendError(
                        404,
                        "Parent resource not found: " + PARENT_PATH
                );
                return;
            }

            LOG.info("Parent resource found: {}", PARENT_PATH);

            // 3. Adapt ResourceResolver to PageManager
            PageManager pageManager =
                    resolver.adaptTo(PageManager.class);

            if (pageManager == null) {
                response.sendError(500, "PageManager is unavailable");
                return;
            }

            // 4. Get parent page
            Page parentPage = pageManager.getPage(PARENT_PATH);

            if (parentPage == null) {
                response.sendError(
                        400,
                        "Parent resource exists but is not an AEM page"
                );
                return;
            }

            LOG.info("Parent page found: {}", parentPage.getPath());

            // 5. Get immediate child pages
            Iterator<Page> children = parentPage.listChildren();

            int updatedCount = 0;
            int skippedCount = 0;

            // 6. Iterate through child pages
            while (children.hasNext()) {

                Page childPage = children.next();

                LOG.info("Processing child page: {}", childPage.getPath());

                // Get jcr:content resource
                Resource contentResource =
                        childPage.getContentResource();

                if (contentResource == null) {
                    LOG.warn(
                            "jcr:content not found for {}",
                            childPage.getPath()
                    );
                    skippedCount++;
                    continue;
                }

                // Adapt to ModifiableValueMap
                ModifiableValueMap properties =
                        contentResource.adaptTo(ModifiableValueMap.class);

                if (properties == null) {
                    LOG.warn(
                            "Cannot modify properties for {}",
                            childPage.getPath()
                    );
                    skippedCount++;
                    continue;
                }

                // Get existing jcr:title
                String currentTitle =
                        properties.get("jcr:title", String.class);

                if (currentTitle == null || currentTitle.trim().isEmpty()) {
                    LOG.warn(
                            "Title missing for {}",
                            childPage.getPath()
                    );
                    skippedCount++;
                    continue;
                }

                // Prevent duplicate suffix
                if (currentTitle.endsWith(SUFFIX)) {
                    LOG.info(
                            "Title already updated: {}",
                            childPage.getPath()
                    );
                    skippedCount++;
                    continue;
                }

                // Update title
                String updatedTitle = currentTitle + SUFFIX;

                properties.put("jcr:title", updatedTitle);

                updatedCount++;

                LOG.info(
                        "Updated {} : {}",
                        childPage.getPath(),
                        updatedTitle
                );
            }

            // 7. Commit repository changes
            resolver.commit();

            LOG.info("All page title changes committed successfully");

            // 8. Send response
            response.setStatus(
                    SlingHttpServletResponse.SC_OK
            );

            response.getWriter().write(
                    "Page title update completed successfully!\n" +
                            "Parent Page: " + PARENT_PATH + "\n" +
                            "Updated Pages: " + updatedCount + "\n" +
                            "Skipped Pages: " + skippedCount
            );

        } catch (Exception e) {

            LOG.error("Error while updating page titles", e);

            if (resolver != null && resolver.isLive()) {
                try {
                    resolver.revert();
                } catch (Exception revertException) {
                    LOG.error("Unable to revert pending changes", revertException);
                }
            }

            if (!response.isCommitted()) {
                response.sendError(
                        SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Failed to update page titles. Check AEM error logs."
                );
            }

        } finally {

            // 9. Close service ResourceResolver
            if (resolver != null && resolver.isLive()) {
                resolver.close();
                LOG.info("Service ResourceResolver closed");
            }
        }
    }
}
