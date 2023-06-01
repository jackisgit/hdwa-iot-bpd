title IEPC_BPD_NYCJ
chcp 65001
for %%j in (iot*.jar) do  java -jar -Dfile.encoding=utf-8 -Dspring.profiles.active=chongqing_banan  %%j