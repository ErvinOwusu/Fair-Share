# FairShare Java coding standard

FairShare uses Oracle’s archived [Code Conventions for the Java Programming Language](https://www.oracle.com/java/technologies/cc-java-programming-language.html) as the basis for its Java 21 style. This standard covers backend code, Java tests, and the prototype classes.

- Indent blocks with four spaces and use eight spaces when a wrapped expression needs a continuation indent. Put opening braces on the declaration or control statement line and align closing braces with the start of that statement. Always use braces for `if`, `else`, and loop bodies.
- Keep Java code lines at 80 characters or fewer. Wrap at an argument separator or before an operator where it makes the expression easier to read. Fully qualified imports and embedded SQL or JSON text can exceed 80 characters when keeping them intact helps readability.
- Use lowercase package names under `com.fairshare`, UpperCamelCase for types, lowerCamelCase for methods and variables, and UPPER_SNAKE_CASE for constants. Preserve API field names with serialization annotations when they differ from Java names.
- Separate package, import, and type declarations with blank lines. Use explicit imports. Put class constants and fields before constructors and methods. Separate methods and logical blocks with blank lines, and use spaces around binary operators and after commas.
- Name reusable limits, timeouts, and conversion factors. Keep self-explanatory test data and single-use validation values near the code they describe.
- Use Javadoc for public contracts that need explanation. Use implementation comments to explain decisions and constraints. Git and Maven track source history and version information for Java files. Preserve any existing license and attribution notices.
- Use Java 21 features such as records and text blocks where appropriate. Declare a local variable when its value can be initialized and keep it close to its use.

Run `./mvnw clean verify` in `fairshare-backend` before submitting Java changes. Use the conventions above when reviewing the diff.
