# CI notifications

Successful builds are authorized to post their JAR and mention the configured role on Discord. Preserve this behavior when pushing. Do not set or override `DISCORD_BUILD_WEBHOOK_URL` through Git push options or pipeline variables, including with an empty value. The environment-scoped project variable supplies the webhook. Never expose the webhook URL in logs or commits.
