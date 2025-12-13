# Spring Configuration Architecture Graph

## Mermaid Graph Code

```mermaid
graph TB
    A[Configuration Class] --> B[Spring Container]
    B --> C[Two Separate Responsibilities]
    
    C --> D[WebMvcConfigurer Implementation]
    D --> E[MVC Layer Configuration]
    E --> F[Interceptors, Resources, Message Converters]
    
    C --> G[@Bean Method Definitions]
    G --> H[Bean Registration]
    H --> I[Any Type of Bean]
    I --> J[FilterRegistrationBean, Service Bean, etc.]

    %% Additional styling
    classDef configClass fill:#e1f5fe
    classDef container fill:#f3e5f5
    classDef mvcConfig fill:#e8f5e8
    classDef beanConfig fill:#fff3e0
    
    class A configClass
    class B container
    class D,E,F mvcConfig
    class G,H,I,J beanConfig
```

## Graph Description

This diagram illustrates the dual responsibility pattern of Spring configuration classes:

1. **Configuration Class**: The root class annotated with `@Configuration`
2. **Spring Container**: The IoC container that manages all beans
3. **Two Separate Responsibilities**: The configuration class can serve both MVC configuration and general bean registration
4. **WebMvcConfigurer Implementation**: Handles MVC-specific configurations like interceptors, resources, and message converters
5. **@Bean Method Definitions**: Handles general bean registration for any type of component
6. **Any Type of Bean**: Can include FilterRegistrationBean, Service beans, Configuration beans, etc.

## Key Points

- **Separation of Concerns**: The same configuration class can handle both MVC-layer and general application concerns
- **Flexibility**: `@Bean` methods can register any type of bean, including filters, services, etc.
- **MVC Focus**: `WebMvcConfigurer` specifically handles MVC-related configurations
- **Bean Registration**: `@Bean` methods handle general bean registration in the Spring container

This architecture allows for clean organization of configuration logic while maintaining the flexibility to register any needed components.