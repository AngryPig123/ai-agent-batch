package com.ai.agent.batch.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
@ToString
@AllArgsConstructor
public class H2Section {

    private final String heading;
    private final String content;

}
