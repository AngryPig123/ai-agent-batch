• 무슨 서비스인지

- Spring Batch로 Jekyll 블로그 사이트맵(blog.sitemap-url)을 읽어 모든 글 URL을 추출하고, Jsoup으로 본문/메타 정보를 파싱해 Postgres blog_post 테이블에 upsert하는 배치 애플리케이션.
- 핵심 플로우: BlogCatalogSyncJobConfig → BlogCatalogSyncService.syncAll() → BlogSourceClient( JekyllSitemapClient) → BlogPostParser(JsoupBlogPostParser) → BlogPostRepository(JpaBlogPostRepository) 저장.

헥사고날 관점 점검

- 계층 구분: domain(엔티티/ID/도메인 예외), application(use case + 포트), infrastructure(JPA/외부 HTTP/파서)로 기본 분리는 되어 있어 패키지 수준의 의존 방향은 대체로 적합.
- 포트 사용: 출력 포트(application.port.out.*)는 존재하고 구현이 인프라에 있음(infrastructure.persistence, infrastructure.client, infrastructure.parser). 입력 포트는 SyncBlogCatalogUseCase가 있지만 application.service 아래에
  위치해 포트와 구현이 섞여 있음(가독성·치환성 저하).
- 어댑터 구분: 인바운드 어댑터(스케줄/REST 등)가 별도 패키지로 분리되어 있지 않고 Batch 설정(job.config)이 바로 애플리케이션 서비스에 의존. 추후 다른 진입점이 생기면 adapter.in.batch와 같은 패키지로 분리하는 편이 명확.
- 도메인 순수성: 도메인 모델이 라이브러리/프레임워크에 의존하지 않고, 상태 변경 로직(updateFrom, needsUpdate)이 도메인 안에 있어 방향성은 좋음.
- 매퍼 계층: BlogPostApplicationMapper, BlogPostPersistenceMapper로 변환 책임을 분리해 어댑터끼리 결합도를 낮춘 것은 헥사고날 의도에 부합.

개선 제안 (우선순위순)

1. 입력 포트 패키지 분리: application.port.in.SyncBlogCatalogUseCase로 옮기고 구현은 application.service.BlogCatalogSyncService에 두어 “포트 ↔ 어댑터” 구조를 명확히. 관련 의존도 job.config가 포트에만 의존하도록 수정.
2. 인바운드 어댑터 명시: 배치 진입점은 adapter.in.batch(또는 infrastructure.batch 대신 adapter.in) 패키지로 두어 외부 프레임워크(Spring Batch) 의존을 경계 밖에 위치시키기.
3. 영속 매핑 정교화: BlogPostPersistenceMapper.toEntity가 createdAt/updatedAt에 Instant.now()를 넣어 DB 값이 손실됨(infrastructure/persistence/mapper/BlogPostPersistenceMapper.java). DB 필드를 반영하거나 JPA 엔티티에서 읽은 값
   을 사용하도록 수정.
4. 예외/로그 메시지 인코딩: JekyllSitemapClient, JsoupBlogPostParser의 한글 로그가 깨짐. UTF-8 리소스나 StandardCharsets.UTF_8로 정리 필요(운영 가독성).
5. 테스트 계층: 현재 통합 테스트 하나(JekyllSitemapClientTest)가 서비스와 인프라를 모두 엮어 실행. 포트 단위 단위테스트(파서, 리포지토리)와 도메인 단위 테스트를 추가해 헥사고날의 교체 가능성을 검증하면 구조적 이점을 살릴 수 있
   음.