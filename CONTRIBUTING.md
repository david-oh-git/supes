# Commit message guidelines

Use Conventional Commits: `type(scope): summary`

- Write the summary in the imperative, lowercase, with no trailing period.
- Common types: `feat`, `fix`, `refactor`, `chore`, `test`, `docs`, `build`.
- Use a scope when it adds context (e.g. the affected feature or module).
- No emojis.

## Good examples

```
feat(search): add superhero search results list
fix(network): route ktor logging through napier
refactor(search): extract hero item into its own composable
chore(deps): bump agp to 8.13
test(api): cover search error responses with mock engine
docs(contributing): document commit message format
```

## Bad examples

```
FEATURE : search heroes added.
bug fix + more changes
fix
moved stuff around, also fixed the thing, updated deps 👌🏿
```
