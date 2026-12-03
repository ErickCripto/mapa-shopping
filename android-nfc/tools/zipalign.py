import zipfile,sys
src,dst=sys.argv[1],sys.argv[2]
zi=zipfile.ZipFile(src); zo=zipfile.ZipFile(dst,'w')
for i in zi.infolist():
    data=zi.read(i)
    n=zipfile.ZipInfo(i.filename,date_time=i.date_time); n.compress_type=i.compress_type; n.external_attr=i.external_attr
    if i.compress_type==zipfile.ZIP_STORED:
        pos=zo.fp.tell(); base=pos+30+len(i.filename.encode())
        pad=(-base)%4
        n.extra=b'\x00'*pad if pad<4 else b''
        if pad and pad<4:
            # extra field must be valid-ish: use padding header id 0xD935 needs 4 bytes; zeros accepted by Android
            pass
    zo.writestr(n,data)
zo.close()
