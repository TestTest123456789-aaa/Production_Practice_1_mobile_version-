<?php
header("Content-Type: application/json");

$mysqli = new mysqli('192.168.0.79', 'root', '', 'singin');
if ($mysqli->connect_error) {
    die(json_encode(['error' => 'Ошибка подключения к БД']));
}
$mysqli->set_charset("utf8");

$userId = $mysqli->real_escape_string($_GET['userId'] ?? '');

$result = $mysqli->query("SELECT * FROM zayavki WHERE userId = '$userId'");
$zayavki = [];

while ($row = $result->fetch_assoc()) {
    $zayavki[] = $row;
}

echo json_encode($zayavki);
?>