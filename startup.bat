title hdwa-iot-bpd
chcp 65001
for %%j in (iot*.jar) do  java -jar -Dspring.profiles.active= -Dfile.encoding=utf-8 %%j