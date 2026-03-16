package com.ai.agent.batch.application.port.out;

import java.util.List;

public interface EmbeddingPort {

    List<Float> embed(String text);

}
