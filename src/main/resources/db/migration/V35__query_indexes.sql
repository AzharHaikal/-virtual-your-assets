-- Index audit 25-12-2026: every query the application sends was checked with
-- EXPLAIN (GENERIC_PLAN) and enable_seqscan = off. These indexes cover the lookups and foreign keys
-- that had no usable index. All are small (per-member or partial) and cheap to maintain.

-- Login, logout everywhere, PIN/contact change: DELETE/SELECT ... WHERE user_id = ? (was a full scan).
CREATE INDEX IF NOT EXISTS idx_member_token_user ON idp.member_token (user_id);

-- Admin login: findByEmailIgnoreCase -> upper(email) = upper(?), same as idp.member.
CREATE INDEX IF NOT EXISTS idx_admin_email_upper ON admin_idp.admin (upper(email));

-- Mood tags of a member (list, count, name check). The unique index starts with COALESCE(member_id, ''),
-- which a plain member_id = ? cannot use.
CREATE INDEX IF NOT EXISTS idx_mood_tag_member ON wellbeing.mood_tag (member_id) WHERE deleted_at IS NULL;

-- Goal due reminders (daily job): active goals due in a date range, across all members.
CREATE INDEX IF NOT EXISTS idx_goal_active_due ON wellbeing.goal (due_date)
    WHERE status = 'ACTIVE' AND deleted_at IS NULL;

-- System status: MAX(sent_at) of sent deliveries, answered from the end of the index.
CREATE INDEX IF NOT EXISTS idx_notification_delivery_sent ON notification.notification_delivery (sent_at)
    WHERE status = 'SENT';

-- Admin report list: all reports, newest first.
CREATE INDEX IF NOT EXISTS idx_user_report_created ON idp.user_report (created_at DESC);

-- Foreign keys without an index of their own: a delete of the parent row (or the ON DELETE CASCADE of
-- notification_delivery) would otherwise scan the whole child table.
CREATE INDEX IF NOT EXISTS idx_notification_delivery_notification ON notification.notification_delivery (notification_id);
CREATE INDEX IF NOT EXISTS idx_mood_entry_tag_tag ON wellbeing.mood_entry_tag (mood_tag_id);
CREATE INDEX IF NOT EXISTS idx_transaction_category ON transaction_finance.transaction (category_id);
CREATE INDEX IF NOT EXISTS idx_budget_category ON transaction_finance.budget (category_id);
