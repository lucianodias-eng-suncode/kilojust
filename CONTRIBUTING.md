# Contributing

This project is small on purpose. Changes are reviewed against the tests and the limits written in the README.

## Run the tests locally

Requires JDK 17 or newer and Maven 3.9.

```bash
bash test.sh
```

CI runs the tests on Linux, macOS and Windows.

## Commits and pull requests

- Branch from `main`, open a pull request; it is squash merged after CI is green.
- Conventional Commits, in English, one logical change each.
- Behaviour changes come with a test; a changed limit comes with a README change.
- Never commit secrets or personal data.
- Security issues: do not open a PR or an issue; follow [SECURITY.md](SECURITY.md).
