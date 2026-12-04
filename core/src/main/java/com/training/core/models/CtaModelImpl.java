
package com.training.core.models;

import java.net.URI;
import java.net.URISyntaxException;

import javax.annotation.PostConstruct;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;

@Model(
        adaptables = Resource.class,
        adapters = CtaModel.class,
        resourceType = "sunnycloud/components/cta",
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CtaModelImpl implements CtaModel {

    private static final Logger LOG =
            LoggerFactory.getLogger(CtaModelImpl.class);

    @ValueMapValue
    private String linkPath;

    @SlingObject
    private ResourceResolver resourceResolver;

    private String linkUrl;
    private String target;
    private boolean valid = false;

    @PostConstruct
    protected void init() {

        LOG.info("CTA Model initialization started");

        if (linkPath == null || linkPath.trim().isEmpty()) {
            LOG.warn("CTA link path is missing");
            return;
        }

        String path = linkPath.trim();

        if (path.startsWith("/content/")) {
            processInternalLink(path);
        } else {
            processExternalLink(path);
        }

        LOG.info("CTA Model initialization completed. Valid: {}", valid);
    }

    private void processInternalLink(String path) {

        LOG.info("Processing internal link");

        if (path.contains("..") ||
                path.contains("?") ||
                path.contains("#")) {
            LOG.warn("Invalid internal page path");
            return;
        }

        if (resourceResolver == null) {
            LOG.error("ResourceResolver is unavailable");
            return;
        }

        PageManager pageManager =
                resourceResolver.adaptTo(PageManager.class);

        if (pageManager == null) {
            LOG.error("PageManager is unavailable");
            return;
        }

        Page page = pageManager.getPage(path);

        if (page == null) {
            LOG.warn("Selected resource is not an AEM page");
            return;
        }

        String resolvedPath = page.getPath();

        linkUrl = resolvedPath.endsWith(".html")
                ? resolvedPath
                : resolvedPath + ".html";

        target = "_self";
        valid = true;

        LOG.info("Internal CTA URL successfully generated");
    }

    private void processExternalLink(String url) {

        LOG.info("Processing external link");

        if (!isValidExternalUrl(url)) {
            LOG.warn("External URL validation failed");
            return;
        }

        linkUrl = url;
        target = "_blank";
        valid = true;

        LOG.info("External CTA URL successfully generated");
    }

    private boolean isValidExternalUrl(String url) {

        try {

            URI uri = new URI(url);

            String scheme = uri.getScheme();

            return scheme != null
                    && ("http".equalsIgnoreCase(scheme)
                    || "https".equalsIgnoreCase(scheme))
                    && uri.getHost() != null;

        } catch (URISyntaxException e) {

            LOG.warn("Invalid external URL syntax");
            return false;
        }
    }

    @Override
    public String getLinkUrl() {
        return linkUrl;
    }

    @Override
    public String getTarget() {
        return target;
    }

    @Override
    public boolean isValid() {
        return valid;
    }
}
