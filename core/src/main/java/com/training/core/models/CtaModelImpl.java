package com.training.core.models;

import javax.annotation.PostConstruct;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.net.URI;
import java.net.URISyntaxException;

@Model(adaptables = Resource.class, adapters = CtaModel.class,
        resourceType = "sunnycloud/components/cta",
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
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
        LOG.info("Link component initialization started");
        if (linkType == null || linkType.trim().isEmpty()) {
            LOG.warn("Link type is missing");
            return;
        }
        if ("internal".equalsIgnoreCase(linkType)) {
            processInternalLink();
        } else if ("external".equalsIgnoreCase(linkType)) {
            processExternalLink();
        } else {
            LOG.warn("Invalid link type: {}", linkType);
        }
        LOG.info("Link component initialization completed. Valid: {}", valid);
    }
    private void processInternalLink() {
        LOG.info("Processing internal link");
        if (internalPath == null || internalPath.trim().isEmpty()) {
            LOG.warn("Internal path is missing");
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
            LOG.warn("Invalid internal path");
            return;
        }
        // Resolve the selected path using ResourceResolver
        Resource pageResource = resourceResolver.getResource(path);
        if (pageResource == null) {
            LOG.warn("Internal resource not found: {}", path);
            return;
        }
        // Extract the resolved resource path
        String resolvedPath = pageResource.getPath();
        // Add .html extension
        linkUrl = resolvedPath.endsWith(".html")
                ? resolvedPath
                : resolvedPath + ".html";
        // Internal link opens in the same tab
        target = "_self";
        valid = true;
        LOG.info("Internal URL generated: {}", linkUrl);
    }
    private void processExternalLink() {
        LOG.info("Processing external link");
        if (externalUrl == null || externalUrl.trim().isEmpty()) {
            LOG.warn("External URL is missing");
            return;
        }
        String url = externalUrl.trim();
        if (!isValidExternalUrl(url)) {
            LOG.warn("Invalid external URL");
            return;
        }
        // Preserve external URL as entered
        linkUrl = url;
        // External link opens in a new tab
        target = "_blank";
        valid = true;
        LOG.info("External URL generated: {}", linkUrl);
    }
    private boolean isValidExternalUrl(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null) {
                return false;
            }
            if ("http".equalsIgnoreCase(scheme) ||
                    "https".equalsIgnoreCase(scheme)) {
                return uri.getHost() != null;
            }
            return false;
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