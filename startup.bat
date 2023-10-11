title IEPC_BPD
chcp 65001
for %%j in (iot*.jar) do  java -jar -Dfile.encoding=utf-8 -Dspring.profiles.active=chongqing_wanzhou  %%j