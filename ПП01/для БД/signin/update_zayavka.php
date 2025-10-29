<?php
header("Content-Type: application/json");
$mysqli = new mysqli('192.168.0.79', 'root', '', 'singin');

if ($mysqli->connect_error) {
    echo json_encode(['error' => 'Ошибка подключения к БД']);
    exit;
}

$mysqli->set_charset("utf8");

$id = $mysqli->real_escape_string($_GET['id'] ?? '');
$zakazchik = $mysqli->real_escape_string($_GET['zakazchik'] ?? '');
$tip_Ekskursi = $mysqli->real_escape_string($_GET['tip_Ekskursi'] ?? '');
$kolvo_lydey = $mysqli->real_escape_string($_GET['kolvo_lydey'] ?? '');
$contact_Phone = $mysqli->real_escape_string($_GET['contact_Phone'] ?? '');
$data_Ispolnenia = $mysqli->real_escape_string($_GET['data_Ispolnenia'] ?? '');
$vremya_ekskursii = $mysqli->real_escape_string($_GET['vremya_ekskursii'] ?? '');
$contact_Email = $mysqli->real_escape_string($_GET['contact_Email'] ?? '');

$sql = "UPDATE zayavki SET
    zakazchik = '$zakazchik',
    tip_Ekskursi = '$tip_Ekskursi',
    kolvo_lydey = '$kolvo_lydey',
    contact_Phone = '$contact_Phone',
    data_Ispolnenia = '$data_Ispolnenia',
    vremya_ekskursii = '$vremya_ekskursii',
    contact_Email = '$contact_Email'
WHERE id = '$id'";

if ($mysqli->query($sql)) {
    echo json_encode(['result' => 'success']);
} else {
    echo json_encode(['error' => 'Ошибка обновления: ' . $mysqli->error]);
}
?>