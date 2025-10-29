<?php
header("Content-Type: application/json");
$mysqli = new mysqli('192.168.0.79', 'root', '', 'singin');

if ($mysqli->connect_error) {
    echo json_encode(['error' => 'Ошибка подключения к БД']);
    exit;
}

$mysqli->set_charset("utf8");

$id = $mysqli->real_escape_string($_GET['id'] ?? '');

if (empty($id)) {
    echo json_encode(['error' => 'ID заявки не указано']);
    exit;
}

$query = $mysqli->query("DELETE FROM zayavki WHERE id = '$id'");

if ($query) {
    echo json_encode(['result' => 'success']);
} else {
    echo json_encode(['error' => 'Ошибка удаления: ' . $mysqli->error]);
}
?>