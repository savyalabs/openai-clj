# Webhooks

Set the signing secret on the client. Then pass the unchanged payload and
request headers to `verify-signature` or `unwrap`.

```clojure
(def webhook-client (openai/client {:webhook-secret "whsec_..."}))
(webhooks/verify-signature webhook-client raw-body headers)
(webhooks/unwrap webhook-client raw-body headers)
```

Webhook payloads can include the `safety_alert.created` and
`safety_org_alert.created` event types. `unwrap` converts these events using the
same generic SDK object mapping as other webhook events.

Create, update, and test endpoints accept `:agent.session.async-action-requested`.
Unwrapped async action events include the session ID and requested action turn
and call IDs. `live.transport.connected` events may include `:app` data.
