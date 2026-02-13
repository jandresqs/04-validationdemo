# ✅ Spring Boot Validation Demo – Bean Validation & Custom Constraints

This project demonstrates **comprehensive form validation** in a Spring Boot web application using **Jakarta Bean Validation (formerly JSR-380)**. It covers standard validation annotations, **custom constraint creation**, error message internationalisation, and seamless integration with **Thymeleaf** for displaying validation errors.

---

## 📁 Project Structure

```
04-validationdemo/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── dev/jaqs/springdemo/mvc/
│   │   │       ├── ValidationdemoApplication.java          # 🚪 Spring Boot entry point
│   │   │       ├── controller/
│   │   │       │   └── CustomerController.java             # 🎮 Handles form with validation
│   │   │       ├── model/
│   │   │       │   └── Customer.java                       # 🧱 Model with validation annotations
│   │   │       └── validation/
│   │   │           ├── CourseCode.java                     # 🏷️ Custom annotation
│   │   │           └── CourseCodeConstraintValidator.java  # 🔍 Validation logic for @CourseCode
│   │   └── resources/
│   │       ├── static/css/
│   │       │   └── style.css                               # 🎨 Error styling
│   │       ├── templates/
│   │       │   ├── customer-form.html                      # 📝 Form with error placeholders
│   │       │   └── confirmation.html                       # 📄 Success view
│   │       ├── application.properties                       # ⚙️ Spring config (empty)
│   │       └── messages.properties                          # 📝 Custom validation messages
│   └── test/
└── pom.xml                                                  # 📦 Dependencies (Spring Boot, validation, Thymeleaf)
```

---

## 🛠️ Dependencies (pom.xml)

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

- `spring-boot-starter-validation` brings Jakarta Bean Validation API + Hibernate Validator (reference implementation).
- `spring-boot-starter-thymeleaf` for server-side HTML rendering.
- `spring-boot-starter-web` provides Spring MVC and embedded Tomcat.

---

## 🧱 Model Class with Validation Annotations

The `Customer` class is the **form-backing object**. Each field is annotated with validation constraints.

```java
public class Customer {

    @NotNull(message = "is required")
    @Size(min = 1, message = "is required")
    private String firstName;

    @NotNull(message = "is required")
    @Size(min = 1, message = "is required")
    private String lastName;

    @NotNull(message = "is required")
    @Min(value = 0, message = "must be >= 0")
    @Max(value = 10, message = "must be <= 10")
    private Integer freePasses;          // Wrapper type to detect null

    @NotNull(message = "is required")
    @Pattern(regexp = "^[a-zA-Z0-9]{5}$", 
             message = "must be exactly 5 alphanumeric chars")
    private String postalCode;

    @CourseCode(value = "COD", message = "must start with COD")
    private String courseCode;

    // getters & setters, no-arg constructor
}
```

### 📝 Standard Validation Annotations Used

| Annotation        | Purpose                                                                 | Example                             |
|-------------------|-------------------------------------------------------------------------|-------------------------------------|
| `@NotNull`        | Ensures the property is not `null` (for objects)                        | `@NotNull String firstName`         |
| `@Size`           | Checks if the string length is within bounds                            | `@Size(min=1, max=20)`              |
| `@Min` / `@Max`   | Validates numeric values are ≥ / ≤ given value                          | `@Min(0) @Max(10) Integer freePasses` |
| `@Pattern`        | Validates a string against a regular expression                         | `@Pattern(regexp = "^[A-Z]{5}$")`    |
| `@CourseCode`     | Custom annotation (see below)                                           | `@CourseCode(value="COD")`           |

> ⚠️ **Note**: `freePasses` is declared as `Integer` (wrapper) not `int` so that `@NotNull` can detect missing input (null). Primitives default to 0 and cannot be null.

---

## 🏷️ Custom Validation Annotation – `@CourseCode`

Creating a reusable custom constraint involves three steps:

### 1️⃣ **Define the Annotation** (`CourseCode.java`)

```java
@Constraint(validatedBy = CourseCodeConstraintValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CourseCode {

    String value() default "LUV";                     // default prefix
    String message() default "Must start with LUV";   // default error message
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
```

- `@Constraint` links to the validator class.
- `@Target` specifies where the annotation can be applied (fields, methods).
- `@Retention(RUNTIME)` makes it available at runtime for reflection.
- Three standard elements: `message()`, `groups()`, `payload()` – required by Bean Validation API.
- Additional element `value()` defines the required prefix.

### 2️⃣ **Implement the Validator** (`CourseCodeConstraintValidator.java`)

```java
public class CourseCodeConstraintValidator 
        implements ConstraintValidator<CourseCode, String> {

    private String coursePrefix;

    @Override
    public void initialize(CourseCode courseCode) {
        coursePrefix = courseCode.value();
    }

    @Override
    public boolean isValid(String code, ConstraintValidatorContext context) {
        if (code == null) return true;               // null considered valid? (optional)
        return code.startsWith(coursePrefix);
    }
}
```

- `ConstraintValidator<A, T>` where `A` is the annotation type and `T` the type of field to validate.
- `initialize()` retrieves the prefix value from the annotation.
- `isValid()` contains the actual validation logic – here it checks if the string starts with the given prefix.
- Returning `true` means validation passed; `false` triggers the error message.

### 3️⃣ **Apply the Annotation**

```java
@CourseCode(value = "COD", message = "must start with COD")
private String courseCode;
```

---

## 🎮 Controller & Validation Flow

```java
@Controller
public class CustomerController {

    @InitBinder
    public void initBinder(WebDataBinder dataBinder) {
        StringTrimmerEditor editor = new StringTrimmerEditor(true);
        dataBinder.registerCustomEditor(String.class, editor);
    }

    @GetMapping("/customerForm")
    public String showForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer-form";
    }

    @PostMapping("/processForm")
    public String processForm(
            @Valid @ModelAttribute Customer customer,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "customer-form";
        }
        return "confirmation";
    }
}
```

### 🔄 `@InitBinder` – Trimming Input Strings

- Registers a `StringTrimmerEditor` that **removes leading/trailing whitespace** from all string fields.
- The `true` argument tells it to trim empty strings to `null` (important for `@NotNull` validation).
- This ensures that a field with only spaces becomes `null` and triggers a validation error if `@NotNull` is present.

### ✅ `@Valid` + `BindingResult`

- `@Valid` triggers validation on the `Customer` object before method execution.
- Validation results (errors) are placed in the `BindingResult` parameter that **must immediately follow** the `@Valid` parameter.
- If `bindingResult.hasErrors()` is true, the form view is returned so the user can correct mistakes.
- Otherwise, the confirmation page is shown.

> 💡 Spring automatically adds the `Customer` object (with any invalid values) back to the model, so the form is repopulated with the user’s input.

---

## 📝 Custom Error Messages

### `messages.properties`

```properties
typeMismatch.customer.freePasses=Invalid number
```

- **Spring MVC** uses `messages.properties` (or `ValidationMessages.properties`) to override default error messages.
- The key `typeMismatch.customer.freePasses` handles **type conversion errors** – when the user enters non-numeric text for the `freePasses` field.
- This property file must be placed in the classpath root (`src/main/resources`).

Other validation messages are defined directly in the annotations (e.g., `message = "is required"`). They can also be externalised using keys like `NotNull.customer.firstName`.

---

## 🖥️ Thymeleaf Form with Error Display

### `customer-form.html` (excerpts)

```html
<form th:action="@{/processForm}" th:object="${customer}" method="POST">

    First Name: <input type="text" th:field="*{firstName}"/><br>

    Last Name: <input type="text" th:field="*{lastName}"/>
    <span th:if="${#fields.hasErrors('lastName')}"
          th:errors="*{lastName}"
          class="error"></span><br>

    Free Passes: <input type="text" th:field="*{freePasses}"/>
    <span th:if="${#fields.hasErrors('freePasses')}"
          th:errors="*{freePasses}"
          class="error"></span><br>

    Postal Code: <input type="text" th:field="*{postalCode}"/>
    <span th:if="${#fields.hasErrors('postalCode')}"
          th:errors="*{postalCode}"
          class="error"></span><br>

    Course Code: <input type="text" th:field="*{courseCode}"/>
    <span th:if="${#fields.hasErrors('courseCode')}"
          th:errors="*{courseCode}"
          class="error"></span><br>

    <input type="submit" value="Submit">
</form>
```

- `th:field="*{firstName}"` binds input to model property and preserves submitted values.
- `#fields.hasErrors('fieldName')` checks if a specific field has validation errors.
- `th:errors="*{fieldName}"` displays the error message(s) for that field.
- `class="error"` applies CSS styling (red, italic).

### `confirmation.html`

Displays the validated customer data:

```html
First Name: <span th:text="${customer.firstName}"></span><br>
Last Name: <span th:text="${customer.lastName}"></span><br>
Free Passes: <span th:text="${customer.freePasses}"></span><br>
Postal Code: <span th:text="${customer.postalCode}"></span><br>
Course Code: <span th:text="${customer.courseCode}"></span><br>
```

---

## 🎨 CSS Styling – `style.css`

```css
.error {
    color: red;
    font-style: italic;
}
```

Linked in the HTML using:

```html
<link rel="stylesheet" th:href="@{/css/style.css}">
```

---

## 🧪 How to Run

1. Clone the project and open it in your IDE.
2. Ensure Maven dependencies are resolved (Spring Boot 4.x+ with Java 21).
3. Run `ValidationdemoApplication.main()`.
4. Open browser: [http://localhost:8080/customerForm](http://localhost:8080/customerForm)
5. Test validation:
    - Leave last name blank → error "is required".
    - Enter letters in Free Passes → "Invalid number".
    - Enter postal code with less/more than 5 chars → regex error.
    - Enter course code not starting with "COD" → custom error.

---

## 📚 Key Concepts Learned

| Concept                       | Implementation                                                                 |
|-------------------------------|--------------------------------------------------------------------------------|
| ✅ **Bean Validation**         | Annotations on model class (`@NotNull`, `@Size`, `@Pattern`, etc.)            |
| ✅ **Custom Constraint**       | Create annotation + validator class (`@CourseCode`)                           |
| ✅ **Trigger Validation**      | `@Valid` in controller method parameter                                       |
| ✅ **Error Handling**          | `BindingResult` captures validation errors                                   |
| ✅ **Input Trimming**          | `@InitBinder` with `StringTrimmerEditor` to clean whitespace                 |
| ✅ **Custom Error Messages**   | `messages.properties` for type mismatch, annotation `message` attributes      |
| ✅ **Thymeleaf Error Display** | `#fields.hasErrors`, `th:errors`, `class="error"`                             |
| ✅ **CSS Integration**         | `th:href` for static resources                                                |

---

## 🔜 Next Steps

- Add **internationalisation (i18n)** for validation messages.
- Use **group validation** to validate different subsets of fields.
- Implement **cross-field validation** (e.g., comparing two fields).
- Combine with **Spring Data JPA** to persist valid customer data.

---

## 📖 Resources

- [Jakarta Bean Validation Specification](https://jakarta.ee/specifications/bean-validation/)
- [Spring Boot Validation Guide](https://docs.spring.io/spring-boot/reference/features/validation.html)
- [Thymeleaf + Spring – Validation](https://www.thymeleaf.org/doc/tutorials/3.1/thymeleafspring.html#validation-and-error-messages)

---

**Happy Validating!** 🚀  
If you found this demo helpful, give it a ⭐ on GitHub!