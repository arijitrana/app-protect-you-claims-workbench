import { useRef, useState } from 'react'
import axios from 'axios'
import { toast } from 'react-toastify'
import {
  Alert, Button, CircularProgress, Link, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
} from '@mui/material'
import type { ClaimDetail, ClaimDocument } from '../../types/Types'
import { formatDateTime } from '../../utils/formatDate'
import { formatFileSize } from '../../utils/formatFileSize'
import { useGet } from '../../utils/useGet'

const FILE_TYPES = ['application/pdf', 'image/jpeg', 'image/png']
const MAX_FILE_SIZE = 10 * 1024 * 1024

const checkFile = (file: File) => {
  if (!FILE_TYPES.includes(file.type)) return 'Only PDF, JPEG and PNG files can be attached.'
  if (file.size === 0) return 'This file is empty.'
  if (file.size > MAX_FILE_SIZE) return 'The file is larger than 10 MB.'
  return ''
}

/** The server explains why it refused a file. Other failures get a general message. */
const getUploadError = (error: unknown) => {
  if (axios.isAxiosError(error) && [400, 413].includes(error.response?.status ?? 0)) {
    const message: unknown = error.response?.data?.message
    if (typeof message === 'string') return message
  }
  return 'Unable to attach the file. Please try again.'
}

const saveFile = (content: Blob, fileName: string) => {
  const link = document.createElement('a')
  link.href = URL.createObjectURL(content)
  link.download = fileName
  link.click()
  URL.revokeObjectURL(link.href)
}

const isNotAvailable = (error: unknown) => axios.isAxiosError(error) && error.response?.status === 501

const ClaimDocuments: React.FC<{ claim: ClaimDetail }> = ({ claim }) => {
  const url = `/api/v1/claims/${claim.id}/documents`
  const { data: documents, error, loading, retry, setData } = useGet<ClaimDocument[]>(url)
  const [uploading, setUploading] = useState(false)
  const [uploadError, setUploadError] = useState('')
  const fileInput = useRef<HTMLInputElement>(null)

  const handleFile = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    event.target.value = '' // Lets the user pick the same file again after an error
    if (!file || !documents) return

    const problem = checkFile(file)
    setUploadError(problem)
    if (problem) return

    setUploading(true)
    try {
      const { data } = await axios.postForm<ClaimDocument>(url, { file })
      setData([data, ...documents])
      toast.success(`${data.fileName} attached`)
    } catch (uploadFailure) {
      setUploadError(getUploadError(uploadFailure))
    } finally {
      setUploading(false)
    }
  }

  const handleDownload = async (document: ClaimDocument) => {
    try {
      const { data } = await axios.get<Blob>(`${url}/${document.id}`, { responseType: 'blob' })
      saveFile(data, document.fileName)
    } catch (downloadError) {
      toast.error(isNotAvailable(downloadError)
        ? 'Document download is not available yet.'
        : 'Unable to download the file. Please try again.')
    }
  }

  return (
    <>
      <div className="document-actions">
        <Button variant="contained" disabled={!documents || uploading} onClick={() => fileInput.current?.click()}>
          {uploading ? 'Attaching...' : 'Attach document'}
        </Button>
        <span>PDF, JPEG or PNG, up to 10 MB</span>
        <input ref={fileInput} type="file" hidden accept={FILE_TYPES.join(',')} onChange={handleFile} aria-label="Document file" />
      </div>

      {uploadError && <Alert severity="error" className="document-error" onClose={() => setUploadError('')}>{uploadError}</Alert>}

      {loading && <div className="claim-loading"><CircularProgress aria-label="Loading documents" /></div>}

      {!!error &&
        <Alert severity="error" action={<Button color="inherit" size="small" onClick={retry}>Retry</Button>}>
          Unable to load the documents. Please try again.
        </Alert>
      }

      {documents?.length === 0 && <Alert severity="info">No documents attached yet.</Alert>}

      {!!documents?.length &&
        <TableContainer component={Paper}>
          <Table size="small" aria-label="Documents">
            <TableHead>
              <TableRow>
                <TableCell>File</TableCell>
                <TableCell align="right">Size</TableCell>
                <TableCell>Added by</TableCell>
                <TableCell>Added on</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {documents.map(document => (
                <TableRow key={document.id}>
                  <TableCell className="document-name">
                    <Link component="button" type="button" title="Download" onClick={() => handleDownload(document)}>
                      {document.fileName}
                    </Link>
                  </TableCell>
                  <TableCell align="right">{formatFileSize(document.fileSize)}</TableCell>
                  <TableCell>{document.createdByName}</TableCell>
                  <TableCell>{formatDateTime(document.createdOn)}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      }
    </>
  )
}

export default ClaimDocuments
