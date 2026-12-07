package com.training.core.models;

import java.util.Collections;
import java.util.List;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class PathListModel {

    @ChildResource(name = "paths")
    private List<PathItemModel> paths;

    public List<PathItemModel> getPaths() {
        return paths != null ? paths : Collections.emptyList();
    }
}
