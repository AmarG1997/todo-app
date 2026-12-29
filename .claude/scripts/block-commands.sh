#!/bin/bash
#
# Safety check for this project. Claude Code runs it before every shell command
# (see "hooks" in .claude/settings.json).
#
# It blocks three things:
#   1. the AWS command-line tool
#   2. git push
#   3. anything that could touch the decentcare containers
#
# Exit code 0 lets the command run. Exit code 2 blocks it and shows the reason.

block() {
  echo "Blocked by the project's safety check: $1" >&2
  exit 2
}

# Claude Code sends the command as JSON. If it cannot be read, block it to be safe.
command=$(jq -er '.tool_input.command') || block "it could not read the command (it needs the jq tool)."

# These make sure that only whole words count. A file name such as
# "aidlc-aws-platform-agent.md" is fine.
before='(^|[^[:alnum:]_.-])'
after='([^[:alnum:]_.-]|$)'

# 1. The AWS command-line tool, also when another command starts it.
aws_tool="${before}(aws|awscli|aws-cli)${after}"
[[ $command =~ $aws_tool ]] && block "this project does not use AWS."

# 2. git push, also with options in between, such as "git -C backend push".
git_push="${before}git([[:space:]]+(-[Cc][[:space:]]+[^[:space:]]+|-[^[:space:]]+))*[[:space:]]+push${after}"
[[ $command =~ $git_push ]] && block "this project never pushes to Git."

# 3. The decentcare containers. From here on, capital letters make no difference.
shopt -s nocasematch

# Their name, or one of their ports.
decentcare='decentcare|(^|[^[:digit:]])(5433|6379)([^[:digit:]]|$)'
[[ $command =~ $decentcare ]] && block "decentcare and its ports 5433 and 6379 belong to another project."

# "prune" removes things that belong to any project on this Mac.
prune="docker[[:space:]]+([a-z]+[[:space:]]+)?prune"
[[ $command =~ $prune ]] && block "docker prune could remove decentcare's containers or data."

# These can reach every container on this Mac, so the command has to name todo-app.
containers="docker[[:space:]]+((container|volume|network|desktop)[[:space:]]+)?(attach|cp|disconnect|exec|kill|pause|rename|restart|rm|start|stop|unpause|update)${after}"
ours='(^|[^/])todo-app'
[[ $command =~ $containers && ! $command =~ $ours ]] &&
  block "this could reach the decentcare containers. Name a todo-app container, or use docker compose."

# Docker Compose may only work on todo-app. One decentcare project is just called "docker".
project="compose[^;&|]*[[:space:]](-p|--project-name)[=[:space:]]+([^[:space:]]+)"
[[ $command =~ $project && ${BASH_REMATCH[2]} != todo-app ]] &&
  block "Docker Compose may only work on the todo-app project here."

exit 0
