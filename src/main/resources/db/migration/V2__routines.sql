-- Database routines: triggers, stored procedures, and notification automation

-- Helper: format month/year label
CREATE OR REPLACE FUNCTION format_billing_period(p_month INT, p_year INT)
RETURNS VARCHAR AS $$
BEGIN
    RETURN TO_CHAR(TO_DATE(p_month::TEXT, 'MM'), 'Month') || ' ' || p_year::TEXT;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Helper: build standard notification message
CREATE OR REPLACE FUNCTION build_bill_notification_message(
    p_customer_name VARCHAR,
    p_month INT,
    p_year INT,
    p_amount NUMERIC
)
RETURNS TEXT AS $$
BEGIN
    RETURN 'Dear ' || p_customer_name || ',

Your ' || TRIM(format_billing_period(p_month, p_year)) || ' utility bill of ' ||
           TRIM(TO_CHAR(p_amount, 'FM999,999,999.00')) || ' FRW has been successfully processed.

Thank you for using our services.';
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Trigger: notify customer when a bill is generated
CREATE OR REPLACE FUNCTION trg_notify_on_bill_generated()
RETURNS TRIGGER AS $$
DECLARE
    v_customer_name VARCHAR(200);
BEGIN
    SELECT full_name INTO v_customer_name FROM customers WHERE id = NEW.customer_id;

    INSERT INTO notifications (customer_id, bill_id, subject, message, notification_type, status, sent_at)
    VALUES (
        NEW.customer_id,
        NEW.id,
        'Utility Bill Generated',
        build_bill_notification_message(v_customer_name, NEW.billing_month, NEW.billing_year, NEW.total_amount),
        'BILL_GENERATED',
        'SENT',
        CURRENT_TIMESTAMP
    );

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER after_bill_insert
    AFTER INSERT ON bills
    FOR EACH ROW
    EXECUTE FUNCTION trg_notify_on_bill_generated();

-- Trigger: on full payment, ensure bill is PAID and notify customer
CREATE OR REPLACE FUNCTION trg_handle_payment_insert()
RETURNS TRIGGER AS $$
DECLARE
    v_bill          bills%ROWTYPE;
    v_total_paid    NUMERIC(12, 2);
    v_customer_name VARCHAR(200);
BEGIN
    SELECT * INTO v_bill FROM bills WHERE id = NEW.bill_id FOR UPDATE;

    SELECT COALESCE(SUM(amount_paid), 0)
    INTO v_total_paid
    FROM payments
    WHERE bill_id = NEW.bill_id
      AND payment_status = 'APPROVED';

    UPDATE bills
    SET outstanding_balance = GREATEST(v_bill.total_amount - v_total_paid, 0)
    WHERE id = NEW.bill_id
    RETURNING * INTO v_bill;

    IF v_bill.outstanding_balance = 0 AND v_bill.status <> 'PAID' THEN
        UPDATE bills SET status = 'PAID' WHERE id = NEW.bill_id;

        SELECT full_name INTO v_customer_name FROM customers WHERE id = v_bill.customer_id;

        INSERT INTO notifications (customer_id, bill_id, subject, message, notification_type, status, sent_at)
        VALUES (
            v_bill.customer_id,
            v_bill.id,
            'Payment Complete',
            build_bill_notification_message(v_customer_name, v_bill.billing_month, v_bill.billing_year, v_bill.total_amount),
            'PAYMENT_COMPLETE',
            'SENT',
            CURRENT_TIMESTAMP
        );
    ELSE
        INSERT INTO notifications (customer_id, bill_id, subject, message, notification_type, status, sent_at)
        VALUES (
            v_bill.customer_id,
            v_bill.id,
            'Payment Received',
            'A payment of ' || TRIM(TO_CHAR(NEW.amount_paid, 'FM999,999,999.00')) ||
            ' FRW has been received for bill ' || v_bill.bill_reference || '.',
            'PAYMENT_RECEIVED',
            'SENT',
            CURRENT_TIMESTAMP
        );
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER after_payment_insert
    AFTER INSERT ON payments
    FOR EACH ROW
    EXECUTE FUNCTION trg_handle_payment_insert();

-- Stored procedure: generate bill summary using cursor over meter readings
CREATE OR REPLACE PROCEDURE sp_generate_billing_summary(p_billing_year INT, p_billing_month INT)
LANGUAGE plpgsql
AS $$
DECLARE
    reading_rec RECORD;
    reading_cursor CURSOR FOR
        SELECT mr.id, m.meter_number, c.full_name
        FROM meter_readings mr
        JOIN meters m ON m.id = mr.meter_id
        JOIN customers c ON c.id = m.customer_id
        WHERE mr.reading_year = p_billing_year
          AND mr.reading_month = p_billing_month;
    bill_count INT;
BEGIN
    bill_count := 0;
    OPEN reading_cursor;
    LOOP
        FETCH reading_cursor INTO reading_rec;
        EXIT WHEN NOT FOUND;

        SELECT COUNT(*) INTO bill_count
        FROM bills b
        WHERE b.reading_id = reading_rec.id;

        RAISE NOTICE 'Reading % for meter % (customer: %) - bills: %',
            reading_rec.id, reading_rec.meter_number, reading_rec.full_name, bill_count;
    END LOOP;
    CLOSE reading_cursor;
END;
$$;
