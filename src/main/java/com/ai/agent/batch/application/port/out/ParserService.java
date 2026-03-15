package com.ai.agent.batch.application.port.out;

import java.util.List;

public interface ParserService<T> {

    List<T> extract();

}
