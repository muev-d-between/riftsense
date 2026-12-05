## Summary

<!-- What does this PR change, and why? Link the issue if there is one. -->

## Type

- [ ] Bug fix
- [ ] Feature
- [ ] Data correction
- [ ] Documentation / build
- [ ] Refactor with no user-visible change

## Verification

- [ ] `cd android && ./gradlew lint testDebugUnitTest verifyRoborazziDebug :core:engine:jacocoTestCoverageVerification assembleDebug` passes.
- [ ] Data checks pass when `data/` or `data-pipeline/` changed.
- [ ] New UI is checked in English and Arabic, RTL, and 130% text.
- [ ] New behaviour has tests; bug fixes have a regression test.
- [ ] Goldens are updated only for intentional visual changes.

## Safety and privacy

- [ ] The change does not read, automate, or modify Wild Rift.
- [ ] No keystore, token, password, personal data, or generated build output is included.
- [ ] No analytics, ads, account, or Google Play Services dependency is added.
