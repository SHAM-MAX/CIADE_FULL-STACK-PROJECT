WITH demo_user_roles(email, role_name) AS (
    VALUES
        ('platform.admin@cbm.local', 'SUPER_ADMIN'),
        ('atlas.admin@cbm.local', 'ADMIN'),
        ('atlas.engineer@cbm.local', 'ENGINEER'),
        ('atlas.operator@cbm.local', 'OPERATOR'),
        ('atlas.customer@cbm.local', 'CUSTOMER_USER'),
        ('northwind.admin@cbm.local', 'ADMIN'),
        ('northwind.engineer@cbm.local', 'ENGINEER'),
        ('northwind.operator@cbm.local', 'OPERATOR'),
        ('northwind.customer@cbm.local', 'CUSTOMER_USER'),
        ('heliosteel.admin@cbm.local', 'ADMIN'),
        ('heliosteel.engineer@cbm.local', 'ENGINEER'),
        ('heliosteel.operator@cbm.local', 'OPERATOR'),
        ('heliosteel.customer@cbm.local', 'CUSTOMER_USER')
)
INSERT INTO monitoring.user_roles (user_id, role_id)
SELECT u.id, r.id
FROM demo_user_roles demo
JOIN monitoring.users u ON u.email = demo.email
JOIN monitoring.roles r ON r.name = demo.role_name
ON CONFLICT (user_id, role_id) DO NOTHING;
