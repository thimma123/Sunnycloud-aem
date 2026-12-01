
package com.training.core.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;

import lombok.Getter;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;

import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import static org.apache.sling.api.resource.ResourceResolver.PROPERTY_RESOURCE_TYPE;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Getter
public class CarouselModel {

    private static final Logger LOG =
            LoggerFactory.getLogger(CarouselModel.class);

    @Self
    private Resource resource;

    @SlingObject
    private ResourceResolver resourceResolver;

    @ValueMapValue(name = PROPERTY_RESOURCE_TYPE)
    private String resourceType;

    private String currentPagePath;

    private String message;

    @ChildResource(name = "multiButtons")
    private List<CarouselItemModel> slides;

    @PostConstruct
    protected void init() {

        LOG.info("========== CarouselModel Initialization Started ==========");

        // Identify current component resource
        String resourcePath = resource != null
                ? resource.getPath()
                : "Resource not available";

        LOG.info("Carousel Component Resource Path: {}", resourcePath);

        // Get current page path
        PageManager pageManager = resourceResolver.adaptTo(PageManager.class);

        Page currentPage = pageManager != null
                ? pageManager.getContainingPage(resource)
                : null;

        currentPagePath = currentPage != null
                ? currentPage.getPath()
                : "";

        // Prepare message to display in AEM page
        message = "Carousel Component\n"
                + "Resource type is: " + resourceType + "\n"
                + "Current page is: " + currentPagePath + "\n";

        // Check whether multifield exists
        if (slides == null || slides.isEmpty()) {

            LOG.warn("No carousel multifield items found at: {}", resourcePath);

            slides = Collections.emptyList();
            return;
        }

        LOG.info("Total multifield items retrieved: {}", slides.size());

        // Validate child slide models
        List<CarouselItemModel> validSlides = new ArrayList<>();

        for (CarouselItemModel slide : slides) {

            if (slide != null &&
                    slide.getImagePath() != null &&
                    !slide.getImagePath().trim().isEmpty()) {

                validSlides.add(slide);
            }
        }

        slides = validSlides;

        if (slides.isEmpty()) {

            LOG.warn("No valid carousel slides found at: {}", resourcePath);

        } else {

            LOG.info("Successfully loaded {} carousel slides", slides.size());
        }

        LOG.info("========== CarouselModel Initialization Completed ==========");
    }
}
