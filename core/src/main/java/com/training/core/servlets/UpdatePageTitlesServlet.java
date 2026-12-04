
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

            // Using CommonUtils to get WRITE service resolver
            resolver = CommonUtils.getWriteResolver(resolverFactory);

            // Parent page path
            String parentPath = "/content/sunnycloud/us/en";

            // Get PageManager
            PageManager pageManager =
                    resolver.adaptTo(PageManager.class);

            if (pageManager == null) {
                response.setStatus(500);
                response.getWriter().write("PageManager unavailable");
                return;
            }

            // Get parent page
            Page parentPage = pageManager.getPage(parentPath);

            if (parentPage == null) {
                response.setStatus(404);
                response.getWriter().write("Parent page not found");
                return;
            }

            // Get immediate child pages
            Iterator<Page> children = parentPage.listChildren();

            int count = 0;

            while (children.hasNext()) {

                Page childPage = children.next();

                // Get child page content resource
                Resource contentResource =
                        childPage.getContentResource();

                if (contentResource == null) {
                    continue;
                }

                // Adapt to ModifiableValueMap
                ModifiableValueMap map =
                        contentResource.adaptTo(ModifiableValueMap.class);

                if (map == null) {
                    continue;
                }

                // Get existing title
                String title = map.get("jcr:title", String.class);

                if (title == null || title.trim().isEmpty()) {
                    continue;
                }

                // Avoid duplicate suffix
                if (title.endsWith(" - Updated")) {
                    continue;
                }

                // Update title
                map.put("jcr:title", title + " - Updated");

                count++;
            }

            // Save all changes
            resolver.commit();

            response.getWriter().write(
                    "Successfully updated " + count + " child pages"
            );

        } catch (Exception e) {

            if (resolver != null && resolver.isLive()) {
                resolver.revert();
            }

            response.setStatus(500);

            response.getWriter().write(
                    "Error updating titles: " + e.getMessage()
            );

        } finally {

            // Close service resolver
            if (resolver != null && resolver.isLive()) {
                resolver.close();
            }
        }
    }
}
