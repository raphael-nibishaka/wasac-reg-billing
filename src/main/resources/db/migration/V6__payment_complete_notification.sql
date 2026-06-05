-- Dedicated payment-complete notification message (distinct from bill-generated message)

CREATE OR REPLACE FUNCTION build_payment_complete_message(
    p_customer_name VARCHAR,
    p_month INT,
    p_year INT,
    p_amount NUMERIC
)
RETURNS TEXT AS $$
BEGIN
    RETURN 'Dear ' || p_customer_name || ',

Your payment for the ' || TRIM(format_billing_period(p_month, p_year)) || ' utility bill of ' ||
           TRIM(TO_CHAR(p_amount, 'FM999,999,999.00')) || ' FRW has been received in full. Your account is now settled.

Thank you for using our services.

— WASAC & REG Utility Billing';
END;
$$ LANGUAGE plpgsql IMMUTABLE;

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
            build_payment_complete_message(v_customer_name, v_bill.billing_month, v_bill.billing_year, v_bill.total_amount),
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
