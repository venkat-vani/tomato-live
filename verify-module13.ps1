Write-Host "============================================"
Write-Host " TOMATO LIVE - MODULE 13 VERIFICATION"
Write-Host "============================================"

Write-Host "`n1. ORDER ASSIGNMENT VERIFICATION"

docker exec tomato-mysql mysql -uroot -proot123 --table tomato -e "
SELECT
 COUNT(*) AS total_orders,
 COUNT(oa.id) AS assigned_orders,
 COUNT(DISTINCT oa.order_id) AS unique_orders,
 COUNT(*) - COUNT(oa.id) AS unassigned_orders
FROM orders o
LEFT JOIN order_assignments oa ON oa.order_id=o.id
WHERE o.idempotency_key LIKE 'SIM13-ORDER-%';
"

Write-Host "`n2. DUPLICATE ASSIGNMENT VERIFICATION"

docker exec tomato-mysql mysql -uroot -proot123 --table tomato -e "
SELECT
 COUNT(*) AS total_assignments,
 COUNT(DISTINCT oa.order_id) AS unique_orders,
 COUNT(*) - COUNT(DISTINCT oa.order_id) AS duplicates
FROM order_assignments oa
JOIN orders o ON o.id=oa.order_id
WHERE o.idempotency_key LIKE 'SIM13-ORDER-%';
"

Write-Host "`n3. RIDER CAPACITY VERIFICATION"

docker exec tomato-mysql mysql -uroot -proot123 --table tomato -e "
SELECT
 COUNT(*) AS simulator_riders,
 SUM(current_order_count) AS active_orders,
 SUM(max_capacity) AS total_capacity,
 SUM(current_order_count > max_capacity) AS capacity_violations
FROM riders
WHERE email LIKE 'sim13-rider-%';
"

Write-Host "`n4. REDIS QUEUE VERIFICATION"

docker exec tomato-redis redis-cli LLEN dispatch:queue
docker exec tomato-redis redis-cli LLEN dispatch:failed

Write-Host "`n============================================"
Write-Host " VERIFICATION COMPLETED"
Write-Host "============================================"
