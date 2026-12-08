package com.training.core.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.PostConstruct;

import com.training.core.Constants;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagManager;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class PathItemModel {

    @ValueMapValue
    private String path;

    @SlingObject
    private ResourceResolver resourceResolver;

    private List<TagInfo> tags = new ArrayList<>();

    @PostConstruct
    protected void init() {

        if (path == null || path.trim().isEmpty() || !path.startsWith("/content/") || resourceResolver == null) {
            return;
        }
        Resource pageContent =
                resourceResolver.getResource(path + Constants.JCR_Content);

        if (pageContent == null) {
            return;
        }

        ValueMap properties = pageContent.getValueMap();

        String[] tagIds =
                properties.get("cq:tags", String[].class);

        if (tagIds == null || tagIds.length == 0) {
            return;
        }

        TagManager tagManager =
                resourceResolver.adaptTo(TagManager.class);

        if (tagManager == null) {
            return;
        }

        for (String tagId : tagIds) {

            Tag tag = tagManager.resolve(tagId);

            if (tag != null) {

                tags.add(
                        new TagInfo(
                                tagId,
                                tag.getTitle()
                        )
                );
            }
        }
    }

    public String getPath() {
        return path;
    }

    public List<TagInfo> getTags() {
        return Collections.unmodifiableList(tags);
    }

    public int getTagCount() {
        return tags.size();
    }
}
