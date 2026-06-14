import http.cookiejar
import json
import os
import tempfile
import urllib.parse
import urllib.request

try:
    import openpyxl
except ImportError:
    import subprocess
    subprocess.check_call(["pip", "install", "openpyxl", "-q"])
    import openpyxl

jar = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))
base = "http://localhost:8080/springboot"

data = urllib.parse.urlencode({"username": "115", "password": "123456"}).encode()
req = urllib.request.Request(base + "/counselor/login", data=data, method="POST")
login_body = json.loads(opener.open(req).read().decode())
token = login_body.get("token")
print("login:", login_body)


def import_file(path, label):
    boundary = "----BoundaryDiscImport"
    with open(path, "rb") as f:
        file_data = f.read()
    body = (
        ("--" + boundary + "\r\n").encode()
        + f'Content-Disposition: form-data; name="file"; filename="{os.path.basename(path)}"\r\n'.encode()
        + b"Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet\r\n\r\n"
        + file_data
        + ("\r\n--" + boundary + "--\r\n").encode()
    )
    req = urllib.request.Request(base + "/disciplinaryRecord/importExcel", data=body, method="POST")
    req.add_header("Content-Type", "multipart/form-data; boundary=" + boundary)
    req.add_header("Token", token)
    print(label + ":", opener.open(req).read().decode())


path1 = os.path.join(tempfile.gettempdir(), "disc_openpyxl.xlsx")
wb = openpyxl.Workbook()
ws = wb.active
ws.append(["学号", "学生姓名", "院系", "班级", "违纪类型", "违纪描述", "违纪日期", "状态"])
ws.append(["004", "陈曦", "机械工程学院", "机械设计制造及其自动化八班", "旷课", "测试导入", "2025-01-15", "有效"])
wb.save(path1)
import_file(path1, "openpyxl import")

req = urllib.request.Request(base + "/disciplinaryRecord/exportTemplate")
req.add_header("Token", token)
template_path = os.path.join(tempfile.gettempdir(), "disc_template.xlsx")
with open(template_path, "wb") as f:
    f.write(opener.open(req).read())
print("template saved:", template_path)

wb2 = openpyxl.load_workbook(template_path)
ws2 = wb2.active
print("template headers:", [ws2.cell(1, c).value for c in range(1, 10)])
print("template row2:", [ws2.cell(2, c).value for c in range(1, 10)])
ws2.append(["004", "陈曦", "机械工程学院", "机械设计制造及其自动化八班", "旷课", "测试导入2", "2025-01-16", "有效"])
path2 = os.path.join(tempfile.gettempdir(), "disc_from_template.xlsx")
wb2.save(path2)
import_file(path2, "template-based import")

import_file(template_path, "raw template only (example row)")
