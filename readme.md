
### Swagger 3 核心注解说明

| 注解                   | 用途                             | 示例场景                                 |
|----------------------|--------------------------------|--------------------------------------|
| `@Tag` 类             | 对 API 进行逻辑分组                   | 用户管理、订单管理等模块分类                       |
| `@Operation`  方法     | 描述接口的详细操作信息（摘要、描述等）            | `@Operation(summary = "创建用户")`       |
| `@Parameter` 方法参数    | 描述请求参数（路径/查询/请求头参数）            | `@Parameter(name = "id", in = PATH)` |
| `@RequestBody` 法参数   | 描述请求体结构和内容（通常用于 POST/PUT）      | 配合 `@Schema` 定义 JSON 请求体             |
| `@ApiResponse` 方法    | 定义单个响应状态码和描述                   | `@ApiResponse(responseCode = "404")` |
| `@ApiResponses` 方法/类 | 定义多个响应状态码（组合多个 `@ApiResponse`） | 统一管理接口的所有响应状态                        |
| `@Schema`模型类/字段      | 定义数据模型（DTO/Entity）的字段说明和约束     | `@Schema(description = "用户名")`       |
| `@Hidden`类/方法/字段     | 隐藏接口或字段，不生成文档                  | 内部接口或敏感字段隐藏                          |

### Controller
```java

@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户增删改查接口") // 接口分组
public class UserController {

    @Operation(
            summary = "根据ID查询用户",
            description = "通过用户ID获取详细信息",
            parameters = {
                    @Parameter(name = "id", description = "用户ID", required = true, example = "123")
            }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "用户查询成功",
                    content = @Content(schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        // 业务逻辑
        return ResponseEntity.ok(new UserDto(1L, "张三", "zhangsan@example.com"));
    }

    @Operation(summary = "创建用户", description = "提交用户信息进行注册")
    @ApiResponse(
            responseCode = "201",
            description = "用户创建成功",
            content = @Content(schema = @Schema(implementation = UserDto.class))
    )
    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "用户信息",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserCreateRequest.class)
                    )
            )
            @Valid @RequestBody UserCreateRequest request) {
        // 业务逻辑
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserDto(2L, request.getName(), request.getEmail()));
    }
}
```
### dto
```java
// 响应DTO
@Schema(description = "用户信息响应实体")
public class UserDto {
    @Schema(description = "用户ID", example = "1")
    private Long id;
}
```
### 请求request
```java
import io.swagger.v3.oas.annotations.media.Schema;

// 响应DTO
@Schema(description = "用户信息响应实体")
public class UserDto {
    @Schema(description = "用户ID", example = "1")
    private Long id;
}

// 请求Request
@Schema(description = "用户创建请求")
public class UserCreateRequest {
    @Schema(description = "用户名", required = true, example = "李四")
    private String name;

}
```# project
