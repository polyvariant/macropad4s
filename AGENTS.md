# AGENTS.md

This file contains guidelines for agents operating in this repository.

## Project Structure

This is a Scala CLI project with a flat structure, not an SBT project. Most of the code is kept in the main directory, with no complex directory hierarchy. You must NOT use `sbt` and `sbtn` in this project.
Ignore files that are excluded by git (via .gitignore)

This project is using Scala Native. When compiling, reading errors and looking up usages make sure to learn about Native platform.

## Build, Lint, and Test Commands

### Building the project
```bash
# Compile the project (Scala Native)
scala compile .

# Create a native executable
scala --power package .

# Clean build artifacts
scala clean .
```

### Running tests (if applicable)
```bash
# Run all tests (if test framework is configured)
scala test .

# Run a single test (if using a test framework like ScalaTest)
scala testOnly <test-class-name>
```

### Linting and formatting
```bash
# Format code with scalafmt
scala scalafmt

# Check format without modifying files
scala scalafmtCheck

# Lint with scalac (compile-time checking)
scala compile
```

### Running the application
```bash
# Run the main application (requires proper setup of all source files)
scala run main.scala

# Or execute the pre-built native executable (already built)
./org.polyvariant.macropad4s.App
```

## Code Style Guidelines

### Imports
- Group imports logically: standard library, third-party libraries, project-specific
- Use wildcard imports sparingly
- Import specific members rather than using wildcard imports when possible
- Sort imports alphabetically within each group

### Formatting
- Use Scala 3 syntax where applicable
- Follow Scala Native conventions
- Maintain consistent indentation (2 spaces)
- Keep lines under 120 characters where possible
- Use braces for all control structures, even single-line expressions
- Align parameters in function definitions and calls
- Use explicit types when it improves readability

### Naming Conventions
- Use `camelCase` for variables and methods
- Use `PascalCase` for classes and traits
- Use `SCREAMING_SNAKE_CASE` for constants
- Use descriptive names that clearly express intent
- Avoid abbreviations unless they're widely understood
- Use `is`, `has`, `can` prefixes for boolean methods

### Types
- Prefer immutable collections and data structures
- Use case classes for data containers
- Use sealed traits for algebraic data types
- Prefer `Option` over null values
- Use `Either` for error handling when appropriate
- Avoid raw types when possible

### Error Handling
- Use `cats.effect.IO` for effectful computations
- Handle errors with appropriate error types
- Use `IO.raiseError` or `IO.pure` for error propagation
- Prefer `Either` or custom error types over exceptions when possible
- Use `Resource` for managing resources that require cleanup

### Functional Programming Practices
- Favor immutable data structures
- Use higher-order functions (map, flatMap, etc.) over explicit loops
- Use `cats` and `fs2` for functional effects and streaming
- Prefer function composition over method chaining
- Use `cats.effect` for managing side effects and resource safety

### Documentation
- Document public APIs with Scaladoc
- Add comments for complex logic
- Include examples where helpful
- Keep documentation up to date

### Scala Native Specific Guidelines
- Use `scala.scalanative.unsafe` for low-level operations
- Be mindful of memory management in native code
- Consider portability when using native APIs
- Test thoroughly on target platforms

### Additional Rules
- The project uses Scala 3 with Scala Native
- Dependencies are managed using Scala CLI (indicated by `//> using` directives in source files)
- Code should compile and run without warnings
- Prefer functional approaches over imperative ones when possible

## Security and System Integration Guidelines

### Input Device Access
This project uses `EVIOCGRAB` ioctl to exclusively grab input devices, preventing other programs from receiving input events from the device. This ensures safe, predictable behavior without conflicts.

### Device Detection
To find your specific input device, you can use:
```bash
# Find your device by vendor and product ID
VENDOR="514c"; PRODUCT="8851"; for ev in /dev/input/event*; do udevadm info -q property -n "$ev" | grep -q "ID_VENDOR_ID=${VENDOR}" && udevadm info -q property -n "$ev" | grep -q "ID_MODEL_ID=${PRODUCT}" && echo "$ev"; done
```

This approach provides a secure alternative to proprietary manufacturer software by:
- Directly accessing input devices without third-party executables
- Using exclusive device grabbing to prevent conflicts
- Allowing full control over what key combinations do
- Avoiding the need to grant antivirus exceptions