1.  initialise  project backend and frontend
2. create modules:
    - one-dependencies
    - one-common
    - one-module-server
    - one-module-system
    - one-module-infra
    - one-framework
3. use management login api
    - one-module-system auth controller
    - swagger config
      - one-framework
          - one-spring-boot-starter-web dependency config
          - one-common dependency config -> validation util -> set annotation
          - one-dependencies dependency config


knife4j is optional to use with openapi3,  it can be deleted if not needed
  <dependency>
      <groupId>com.github.xiaoymin</groupId>
      <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
  </dependency>

three dependencies should be replaced in one-common module
  <dependency>
      <groupId>com.fhs-opensource</groupId> <!-- VO 数据翻译 -->
      <artifactId>easy-trans-anno</artifactId> <!-- 默认引入的原因，方便 xxx-module-api 包使用 -->
  </dependency>


  <dependency>
      <groupId>com.alibaba</groupId>
      <artifactId>transmittable-thread-local</artifactId>
  </dependency>