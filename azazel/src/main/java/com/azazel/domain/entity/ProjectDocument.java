package com.azazel.domain.entity;

import com.azazel.domain.enums.AgeRating;
import com.azazel.domain.enums.ProjectType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Document(indexName = "projects")
@Setting(shards = 1, replicas = 0)
@Getter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ProjectDocument {

    @Id
    private String id;

    @Field(type = FieldType.Text, analyzer = "nori")
    private String title;

    @Field(type = FieldType.Text, analyzer = "nori")
    private String description;

    @Field(type = FieldType.Keyword)
    private String ownerUsername;

    @Field(type = FieldType.Keyword)
    private List<String> tags;

    @Field(type = FieldType.Keyword)
    private ProjectType type;

    @Field(type = FieldType.Keyword)
    private AgeRating ageRating;

    @Field(type = FieldType.Boolean)
    private boolean published;

    @Field(type = FieldType.Integer)
    private int viewCount;

    @Field(type = FieldType.Integer)
    private int likeCount;

    @Field(type = FieldType.Text, analyzer = "nori")
    private String characterNames;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime createdAt;

    public static ProjectDocument from(Project p) {
        return ProjectDocument.builder()
                .id(String.valueOf(p.getId()))
                .title(p.getTitle())
                .description(p.getDescription())
                .ownerUsername(p.getOwner().getUsername())
                .tags(p.getTags())
                .type(p.getType())
                .ageRating(p.getAgeRating())
                .published(p.isPublished())
                .viewCount(p.getViewCount())
                .likeCount(p.getLikeCount())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
