# Code Quality

We use several tools to ensure that the quality of our code is good. 

## Unit Tests

To reduce the risk of bugs in our code, we write unit tests using JUnit.
The tests should ideally cover most of the cases that can occur for each method in our code base.
We also use JaCoCo to get an overview of how much of our code is covered by tests, which we use to find out what code we still need to write tests for.

## Checkstyle

We use the Checkstyle plugin to force a consistent code style on our code base.
The plugin is configured to use the Sun code style, but we have decided to add some changes to allow some coding patterns.

### Suppressions

First, we found out that the Sun style does not allow having parameters with the same name as class variables.
We think that this is a good pattern to use in for example constructors, and therefore we have decided to suppress the rule.
Here is an example of the pattern in the UserData class:
```java
public final class UserData {

    private String username;
    private String password;

    public UserData(final String username, final String password) {
        this.username = username;
        this.password = password;
    }
}
```

We have also decided that the method name rules are too strict for the test classes.
We think it is good to have a descriptive name for the test methods, that explains what is being tested.
The descriptive names are more readable with underscores, which are not allowed with the Sun style, and therefore we have also added a suppresion to allow the underscores in test files.

## Spotbugs

We also use Spotbugs to detect common programming patterns that can lead to bugs.
Currently, we have not added any exceptions to Spotbugs, but it could be relevant later if we need to do something that is not allowed by Spotbugs.
In that case, we would have to be extra careful to not introduce any bugs.

## Code reviews

Before any code is merged into the main branch, the code has to be reviewed by other team members.
When more peole look through the code, we increase the chance of spotting potential bugs, and therefore increase the code quality.
