CREATE UNIQUE INDEX IF NOT EXISTS ux_events_outbox_pending_profile_tariff
    ON events_outbox (aggregate_type, aggregate_id)
    WHERE status = 'PENDING';
