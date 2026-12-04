# MCP Tool Inventory

Stable v1.0.0 exposes 36 discoverable tools.

## Status and discovery

- opensuite_status
- get_open_suite_status
- get_native_tool_sinks

## HTTP and native testing

- send_http1_request
- send_http2_request
- create_repeater_tab
- create_repeater_tab_http2
- send_to_intruder

## HTTP history

- get_proxy_http_history
- get_proxy_http_history_recent
- get_proxy_http_history_raw
- get_proxy_http_history_regex

## WebSocket history

- get_proxy_websocket_history
- get_proxy_websocket_history_recent
- get_proxy_websocket_history_regex

## Organizer

- get_organizer_items
- get_organizer_items_recent
- get_organizer_items_regex

## Scanner

- get_scanner_issues
- get_scanner_issues_recent

## Collaborator

- generate_collaborator_payload
- get_collaborator_interactions

## Editor

- get_active_editor_contents
- set_active_editor_contents

## Application controls

- set_proxy_intercept_state
- set_task_execution_engine_state

## Configuration

- output_project_options
- output_user_options
- output_mcp_options
- set_project_options
- set_user_options

## Utilities

- base64_encode
- base64_decode
- url_encode
- url_decode
- generate_random_string

## Important

Verify exact tool names and schemas against the
current source and live MCP tools/list response.

This inventory is a navigation reference, not
a replacement for the actual tool schemas.

Regex searches metadata rather than full raw bodies.

Project and user configuration operations are
intentionally restricted.

Sensitive operations have approval requirements.
