CREATE UNIQUE INDEX IF NOT EXISTS uq_events_outbox_tariff_change_pending
    ON events_outbox (aggregate_id)
    WHERE aggregate_type = 'TARIFF_CHANGE'
    AND event_type = 'tariff.change.requested'
    AND status = 'PENDING';