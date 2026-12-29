# Tracing

Not set up, on purpose. Tracing follows one request through several services.
This app is one Java program and one database, so the request line in the log
already shows the address, the result and the time.

It becomes useful only if the app is split into several services.
