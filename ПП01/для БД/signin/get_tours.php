<?php
header("Content-Type: application/json");

$mysqli = new mysqli('192.168.0.79', 'root', '', 'singin');
if ($mysqli->connect_error) die(json_encode(['error' => 'Ошибка подключения к БД']));
$mysqli->set_charset("utf8");

$result = $mysqli->query("SELECT id, Tip FROM tip_ekskursii ORDER BY Tip ASC");

$tours = [];
while($row = $result->fetch_assoc()) {
    $tours[] = $row;
}

echo json_encode($tours);
?>