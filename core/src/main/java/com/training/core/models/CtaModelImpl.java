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
@Model(adaptables = Resource.class, adapters = CtaModel.class, resourceType = "sunnycloud/components/cta",
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class CtaModelImpl implements CtaModel {

    private static final Logger LOG = LoggerFactory.getLogger(CtaModelImpl.class);

    @ValueMapValue
    private String linkType;

    @ValueMapValue
    private String internalPath;

    @ValueMapValue
    private String externalUrl;

    @SlingObject
    private ResourceResolver resourceResolver;

    private String linkUrl;
    private String target;
    private boolean valid = false;

    @PostConstruct
    protected void init() {
        LOG.info("CTA Model initialization started");
        if (linkType == null || linkType.trim().isEmpty()) {
            LOG.warn("CTA link type is missing");
            return;
        }
        if ("internal".equalsIgnoreCase(linkType)) {
            processInternalLink();
        } else if ("external".equalsIgnoreCase(linkType)) {
            processExternalLink();
        } else {
            LOG.warn("Unsupported CTA link type");
        }
        LOG.info("CTA Model initialization completed. Valid: {}", valid);
    }
    private void processInternalLink() {
        LOG.info("Processing internal link");
        if (internalPath == null || internalPath.trim().isEmpty()) {
            LOG.warn("Internal page path is missing");
            return;
        }
        if (resourceResolver == null) {
            LOG.error("ResourceResolver is unavailable");
            return;
        }
        String path = internalPath.trim();
        if (!path.startsWith("/content/") ||
                path.contains("..") ||
                path.contains("?") ||
                path.contains("#")) {
            LOG.warn("Invalid internal page path");
            return;
        }
        PageManager pageManager = resourceResolver.adaptTo(PageManager.class);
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
        linkUrl = resolvedPath.endsWith(".html") ? resolvedPath : resolvedPath + ".html";
        target = "_self";
        valid = true;
        LOG.info("Internal CTA URL successfully generated");
    }
    private void processExternalLink() {
        LOG.info("Processing external link");
        if (externalUrl == null || externalUrl.trim().isEmpty()) {
            LOG.warn("External URL is missing");
            return;
        }
        String url = externalUrl.trim();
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