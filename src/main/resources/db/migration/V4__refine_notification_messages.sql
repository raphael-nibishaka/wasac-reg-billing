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

Thank you for using our services.

— WASAC & REG Utility Billing';
END;
$$ LANGUAGE plpgsql IMMUTABLE;
