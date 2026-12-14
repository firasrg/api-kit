# Contributing to apikit

Thanks for helping out! Bug reports, ideas, docs and code are all welcome. For larger changes, please open an issue first so we can agree on the approach.

## Requirements

- JDK 17+ (CI runs 17, 21 and 25; Checkstyle only runs on 25+, so use it if you can)
- Git, plus a POSIX shell for the hooks (Git Bash on Windows)
- No Maven install needed: use `./mvnw` (`mvnw.cmd` on Windows)

## Project layout

| Path | What's inside |
| --- | --- |
| `apikit-core` | Framework-independent contracts: services, mapper, resources, pagination, exceptions |
| `apikit-spring` | Spring adapters: JPA services (`spring.data`), MVC resources and error handling (`spring.web`) |
| `apikit-spring-sample` | Runnable Product CRUD example |
| `checkstyle/` | Checkstyle rules and suppressions |
| `.githooks/` | Local checks for branch names, commits, formatting and tests |
| `.github/` | CI, Dependabot and [architecture rules](.github/copilot-instructions.md) |

## Key principles

- `apikit-core` never depends on Spring or any other framework.
- Extend Spring, Spring Data and JPA; don't hide or replace them.
- Prefer small, composable, type-safe contracts over magic.
- Entities are never exposed through the API.
- Avoid new dependencies unless clearly justified.

## Make your change

1. Fork and clone the repository.
2. Run `./mvnw clean install`. This also enables the Git hooks.
3. Create a branch named `<type>/<kebab-case-description>`, up to 100 characters, such as `feat/criteria-specification`.
4. Write your code and tests. Public API needs Javadoc, and every package needs a `package-info.java`. Compiler warnings fail the build.
5. Format and verify:

```bash
./mvnw spotless:apply
./mvnw clean verify
```

## Commit messages

We follow [Conventional Commits](https://www.conventionalcommits.org/), with a 500-character limit for the whole message:

```text
feat(spring): add CoreJpaRepository

Comments:
- optional bullet points
```

**Types:** `feat`, `fix`, `docs`, `config`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`. Add `!` for breaking changes. Only `Signed-off-by` and `Co-authored-by` trailers are allowed.

## Open a pull request

- Branch from `develop`, target `develop` and keep the PR focused. `main` holds released code only.
- Write the title like a commit subject: it becomes the commit on `develop`.
- Explain what changed and why, and link any related issue.

## What happens next

1. **Checks:** CI builds and tests on JDK 17, 21 and 25, and validates the branch name and PR title.
2. **Review:** a maintainer looks at design, API impact, tests and docs, and may ask for changes. Push new commits to the same branch.
3. **Merge:** once checks are green and feedback is addressed, a maintainer squash-merges it.

By contributing, you agree that your work is licensed under the [Apache License 2.0](LICENSE).