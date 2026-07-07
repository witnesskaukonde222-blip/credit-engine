-- V2__seed_demo_data.sql
-- Demo data so the API is immediately usable after first boot.
-- Customer IDs are fixed so the deterministic FeatureComputer
-- always produces the same score for the same customer.

INSERT INTO customer (id, tenant_id, national_id_hash, date_of_birth, gender, region, kyc_status, kyc_verified_at)
VALUES
  ('a1000000-0000-0000-0000-000000000001',
   '00000000-0000-0000-0000-000000000001',
   'e3b0c44298fc1c149afb4c8996fb92427ae41e4649b934ca495991b7852b855',
   '1990-04-15', 'F', 'Harare', 'VERIFIED', now()),

  ('a1000000-0000-0000-0000-000000000002',
   '00000000-0000-0000-0000-000000000001',
   'abc123def456abc123def456abc123def456abc123def456abc123def456abc1',
   '1985-09-22', 'M', 'Bulawayo', 'VERIFIED', now()),

  ('a1000000-0000-0000-0000-000000000003',
   '00000000-0000-0000-0000-000000000001',
   '111aaabbbccc222ddd333eee444fff555aaa666bbb777ccc888ddd999eee000f',
   '1995-01-30', 'M', 'Mutare', 'PENDING', null);

INSERT INTO loan (id, tenant_id, customer_id, principal, interest_rate, term_days,
                  currency, status, disbursement_rail, disbursed_at, due_at, disbursement_ref, decision_id)
VALUES
  ('b2000000-0000-0000-0000-000000000001',
   '00000000-0000-0000-0000-000000000001',
   'a1000000-0000-0000-0000-000000000001',
   320.0000, 0.0850, 30, 'USD', 'ACTIVE', 'WALLET',
   now() - interval '5 days',
   now() + interval '25 days',
   'DSB-DEMO-001', null),

  ('b2000000-0000-0000-0000-000000000002',
   '00000000-0000-0000-0000-000000000001',
   'a1000000-0000-0000-0000-000000000001',
   150.0000, 0.0850, 14, 'USD', 'REPAID', 'WALLET',
   now() - interval '30 days',
   now() - interval '16 days',
   'DSB-DEMO-002', null);

INSERT INTO audit_event (tenant_id, actor, entity_type, entity_id, action, payload, prev_hash, hash)
VALUES (
  '00000000-0000-0000-0000-000000000001',
  'SYSTEM', 'Loan', 'b2000000-0000-0000-0000-000000000001',
  'CREATED', '{"note":"seed data"}',
  '0000000000000000000000000000000000000000000000000000000000000000',
  encode(sha256(('0000000000000000000000000000000000000000000000000000000000000000' ||
                 'b2000000-0000-0000-0000-000000000001' || 'CREATED' || '{"note":"seed data"}')::bytea), 'hex')
);
